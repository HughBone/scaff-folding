#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
mkdir -p build
fetch() {
  if [[ ! -f "build/$1" ]] || ! echo "$2  build/$1" | sha1sum -c --status; then
    curl -fsSL "$3" -o "build/$1"
    echo "$2  build/$1" | sha1sum -c
  fi
}
fetch m.jar 4c2bf9e253762186ec9d85a4583ace96caa2a82e https://piston-data.mojang.com/v1/objects/4c2bf9e253762186ec9d85a4583ace96caa2a82e/client.jar
fetch mix.jar 0cef8519a91129d0c21fa03bb9378f0e8ca810e5 https://maven.fabricmc.net/net/fabricmc/sponge-mixin/0.17.5+mixin.0.8.7/sponge-mixin-0.17.5+mixin.0.8.7.jar
fetch annotations.jar 3d60fd98eb8ade73004f4195c37b6317e02cf3d7 https://libraries.minecraft.net/org/jspecify/jspecify/1.0.1/jspecify-1.0.1.jar
fetch fastutil.jar 34847c23d75288da05c8027eb4475dfffdef1600 https://libraries.minecraft.net/it/unimi/dsi/fastutil/8.5.19/fastutil-8.5.19.jar
rm -rf build/classes
javac --release 25 -proc:none -cp 'build/m.jar:build/mix.jar:build/annotations.jar:build/fastutil.jar' -d build/classes src/folding/*.java
jar cf build/scaff-folding-1.0.0.jar -C build/classes . -C resources . LICENSE
