#!/bin/bash

cd "$(dirname "$0")" || exit 1

case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*) SEP=";" ;;
    *)                    SEP=":" ;;
esac

mkdir -p bin

echo "Compilation..."
javac -encoding UTF-8 -d bin -cp "lib/jdom-2.0.6.jar" metier/*.java IHM/*.java Controleur/*.java

if [ $? -ne 0 ]; then
    echo "Erreur de compilation"
    exit 1
fi

echo "Lancement..."
java -cp "bin${SEP}lib/jdom-2.0.6.jar" Controleur.Controleur