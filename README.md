# PUGOFFICAL pay animations (Fabric, Minecraft 26.3)

## Build on GitHub
1. Make a new repository and upload everything in this folder, including `.github`.
2. Open the Actions tab and wait for "build" to finish.
3. Open that run, download `pugoffical-mod` and unzip it.

If Actions shows nothing, the hidden `.github` folder was not uploaded: use Add file > Create new file,
name it `.github/workflows/build.yml` and paste in the contents of that file.

## Install
Install Fabric Loader for 26.3, then put the mod jar and Fabric API in your `mods` folder.

## Test
Type `!pugtest 500`, `!pugtest 5M`, `!pugtest 50M`, `!pugtest 500M` or `!pugtest 1B` in chat.
