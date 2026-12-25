#!/bin/bash
# shell.sh <vanilla assets dir> : draws the bare room for the client (textures/environment/bed_shell_*.png). To be run when Room.java has changed; needs only a JDK and gson.
P=$(cd "$(dirname "$0")/../.." && pwd); G=${GSON:-/opt/gradle-8.14.3/lib/gson-2.10.jar}; T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
R=$P/src/main/java/com/windykindy49/dreamrift/bed/room; A=$P/src/main/resources/assets
javac -nowarn -cp $G -d $T $R/{Sheet,Strip,Track,Brush,Room,House,Wardrobe,Below,Opened,RoomLight,Lumen}.java $P/tools/cam/Cam.java $P/tools/cam/Shell.java || exit 1
java -Xmx900m -cp $T:$G Shell $A "$1" $A/dreamrift/textures/environment
