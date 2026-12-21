#!/data/data/com.termux/files/usr/bin/sh
# Downloads the free fonts into the mod resources. Run once from the project folder, then commit.
D=src/main/resources/assets/vorklag/font
mkdir -p "$D"
get() { curl -fsSL --retry 3 -o "$D/$1" "$2" && echo "ok  $1" || { rm -f "$D/$1"; echo "FAILED $1"; }; }
get anton.ttf    https://github.com/google/fonts/raw/main/ofl/anton/Anton-Regular.ttf
get poppins.ttf  https://github.com/google/fonts/raw/main/ofl/poppins/Poppins-Medium.ttf
get russoone.ttf https://github.com/google/fonts/raw/main/ofl/russoone/RussoOne-Regular.ttf
