
#!/bin/bash

# Se placer dans le dossier du projet
cd "$(dirname "$0")" || exit 1

# Corriger automatiquement les fins de ligne Windows (CRLF)
sed -i 's/\r$//' "$0" 2>/dev/null

# Déterminer le séparateur du classpath
case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*) SEP=";" ;;
    *)                    SEP=":" ;;
esac

# Bibliothèque nécessaire
CP="lib/jdom-2.0.6.jar"

# Créer le dossier de compilation
mkdir -p bin

# Compiler le projet
echo "Compilation..."
javac -encoding UTF-8 -d bin -cp "$CP" metier/*.java IHM/*.java Controleur/*.java

if [ $? -ne 0 ]; then
    echo "Erreur de compilation"
    exit 1
fi

# Lancer l'application
echo "Lancement..."
java -cp "bin${SEP}${CP}" Controleur.Controleur
