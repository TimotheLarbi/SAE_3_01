#!/bin/bash

cd "$(dirname "$0")" || exit 1

case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*) SEP=";" ;;
    *)                    SEP=":" ;;
esac

CP="lib/jdom-2.0.6.jar${SEP}lib/openpdf-1.3.43.jar"

mkdir -p bin

echo "Compilation..."
javac -encoding UTF-8 -d bin -cp "$CP" metier/*.java IHM/*.java Controleur/*.java

if [ $? -ne 0 ]; then
    echo "Erreur de compilation"
    exit 1
fi

echo "Lancement..."
java -cp "bin${SEP}${CP}" Controleur.Controleur