#!/usr/bin/env bash
# Regenerate docs/media showcase GIFs from CLI --frames + ffmpeg.
#
# Requires: JDK 21, ffmpeg, and a built Gradle wrapper (./gradlew).
# Not wired into CI — run locally when gallery assets need refresh.
#
# Usage (from repo root or anywhere):
#   ./scripts/generate-media.sh
#   JAVA_HOME=/path/to/jdk-21 ./scripts/generate-media.sh
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

MEDIA_DIR="${ROOT}/docs/media"
FPS="${FPS:-10}"
SIZE="${SIZE:-120}"
STEPS="${STEPS:-100}"
PIXEL_SCALE="${PIXEL_SCALE:-2}"

if [[ -z "${JAVA_HOME:-}" ]]; then
  for candidate in \
    /usr/lib/jvm/java-21-openjdk-amd64 \
    /usr/lib/jvm/java-21-openjdk \
    /usr/lib/jvm/jdk-21 \
    "$HOME/.sdkman/candidates/java/current"; do
    if [[ -x "${candidate}/bin/java" ]]; then
      export JAVA_HOME="$candidate"
      break
    fi
  done
fi

die() { echo "error: $*" >&2; exit 1; }

command -v ffmpeg >/dev/null 2>&1 || die "ffmpeg not found (required)"
[[ -x "${ROOT}/gradlew" ]] || die "gradlew missing at ${ROOT}/gradlew"
if [[ -n "${JAVA_HOME:-}" ]]; then
  export PATH="${JAVA_HOME}/bin:${PATH}"
fi
java -version 2>&1 | head -1 || die "java not found (need JDK 21)"

TMP="$(mktemp -d "${TMPDIR:-/tmp}/ca-media.XXXXXX")"
cleanup() { rm -rf "$TMP"; }
trap cleanup EXIT

mkdir -p "$MEDIA_DIR"

# Drop oversized GUI screencast; interactive demos are :demo:run / :demo3d:run.
rm -f "${MEDIA_DIR}/demo-gui.gif"

# CLI writes one still GIF per step; image2 %06d cannot read those as a sequence,
# so we feed a concat demuxer list into palettegen/paletteuse.
#
# Optional: STRIDE (keep every Nth frame, default 1), SCALE (e.g. 0.5, default 1).
assemble_gif() {
  local frame_glob="$1" # basename glob under work, e.g. 'frame*.gif'
  local out="$2"
  local work="$3"
  local fps="${4:-$FPS}"
  local stride="${5:-${STRIDE:-1}}"
  local scale="${6:-${SCALE:-1}}"
  local palette="${work}/palette.png"
  local list="${work}/concat.txt"
  local duration
  duration="$(awk -v f="$fps" 'BEGIN { printf "%.6f", 1.0 / f }')"

  shopt -s nullglob
  local all_frames=("${work}"/${frame_glob})
  shopt -u nullglob
  ((${#all_frames[@]} > 0)) || die "no frames matching ${frame_glob} in ${work}"

  local frames=()
  local i=0
  local f
  for f in "${all_frames[@]}"; do
    if ((i % stride == 0)); then
      frames+=("$f")
    fi
    i=$((i + 1))
  done
  ((${#frames[@]} > 0)) || die "stride=${stride} left no frames in ${work}"

  : >"$list"
  for f in "${frames[@]}"; do
    printf "file '%s'\nduration %s\n" "$f" "$duration" >>"$list"
  done
  # concat demuxer needs the last file repeated without a trailing duration
  printf "file '%s'\n" "${frames[-1]}" >>"$list"

  local vf_gen="palettegen=stats_mode=diff"
  local lavfi="paletteuse=dither=bayer:bayer_scale=5"
  if [[ "$scale" != "1" && "$scale" != "1.0" ]]; then
    vf_gen="scale=iw*${scale}:ih*${scale}:flags=neighbor,${vf_gen}"
    lavfi="scale=iw*${scale}:ih*${scale}:flags=neighbor[x];[x][1:v]${lavfi}"
  else
    lavfi="[0:v][1:v]${lavfi}"
  fi

  ffmpeg -y -hide_banner -loglevel error \
    -f concat -safe 0 -i "$list" \
    -vf "$vf_gen" "$palette"
  ffmpeg -y -hide_banner -loglevel error \
    -f concat -safe 0 -i "$list" -i "$palette" \
    -lavfi "$lavfi" "$out"
  echo "wrote $(basename "$out") ($(du -h "$out" | cut -f1))"
}

run_batch() {
  local name="$1"
  shift
  local work="${TMP}/${name}"
  mkdir -p "$work"
  echo "==> ${name}"
  ./gradlew -q :cli:run --args="$* --frames ${work}"
  assemble_gif 'frame*.gif' "${MEDIA_DIR}/${name}.gif" "$work"
}

run_life3d() {
  local name="life-3d"
  local work="${TMP}/${name}"
  mkdir -p "$work"
  echo "==> ${name} (max-projection)"
  ./gradlew -q :cli:run --args="--ca life-3d --size 32 --steps 60 --pixel-scale 3 --frames ${work}"
  assemble_gif 'maxproj_z_frame*.gif' "${MEDIA_DIR}/${name}.gif" "$work"
}

run_hpp() {
  local name="hpp-reversibility"
  local work="${TMP}/${name}"
  mkdir -p "$work"
  echo "==> ${name}"
  ./gradlew -q :cli:runHPPReversibility --args="--frames ${work} --size ${SIZE} --steps 400 --every 10 --pixel-scale ${PIXEL_SCALE}"
  assemble_gif 'frame*.gif' "${MEDIA_DIR}/${name}.gif" "$work"
}

# Showcase set (gallery + README teaser). Tune SIZE/STEPS/FPS via env.
run_batch falling-sand \
  --ca falling-sand --size "$SIZE" --steps "$STEPS" --pixel-scale "$PIXEL_SCALE"
run_batch forest-fire \
  --ca forest-fire --size "$SIZE" --steps "$STEPS" --pixel-scale "$PIXEL_SCALE"
run_batch wind-forest-fire \
  --ca wind-forest-fire --size "$SIZE" --steps "$STEPS" --pixel-scale "$PIXEL_SCALE" \
  --wind-angle 30 --wind-speed 0.55
run_batch time-tunnel \
  --ca time-tunnel --size "$SIZE" --steps "$STEPS" --pixel-scale "$PIXEL_SCALE"
run_batch cyclic \
  --ca cyclic --size "$SIZE" --steps "$STEPS" --pixel-scale "$PIXEL_SCALE"
run_batch brians-brain \
  --ca brians-brain --size "$SIZE" --steps "$STEPS" --pixel-scale "$PIXEL_SCALE"
run_batch hex-life \
  --ca hex-life --size "$SIZE" --steps "$STEPS" --pixel-scale "$PIXEL_SCALE"
# Emoji tiles are large; smaller grid + stride/scale keeps Pages-friendly size.
STRIDE=2 SCALE=0.5 run_batch emoticon-hodge \
  --ca emoticon-hodge --size 40 --steps 40
run_life3d
run_hpp

echo "done: ${MEDIA_DIR}"
ls -lh "$MEDIA_DIR"
