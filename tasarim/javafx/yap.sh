#!/bin/zsh
# JavaFX arayuz onerisini derler ve ekranlari ekranlar/ klasorune 2x PNG olarak kaydeder.
# Kullanim:
#   ./yap.sh                                   -> tum ekranlar
#   ./yap.sh kule                              -> sadece adinda "kule" gecen ekran
#   JAVAFX_LIB=/yol/javafx-sdk-17/lib ./yap.sh -> JavaFX SDK'si baska bir yerdeyse
cd "$(dirname "$0")" || exit 1

if [[ -n "$JAVAFX_LIB" ]]; then
    MP="$JAVAFX_LIB"
else
    # Maven onbellegindeki JavaFX 17 jar'larini kullan (ornek: javafx-controls-17.0.11-mac-aarch64.jar)
    jarlar=($HOME/.m2/repository/org/openjfx/javafx-{base,graphics,controls}/17*/javafx-*-17*-mac*.jar(N))
    MP=${(j/:/)jarlar}
fi
if [[ -z "$MP" ]]; then
    echo "JavaFX 17 bulunamadi. Ornek: JAVAFX_LIB=/yol/javafx-sdk-17/lib ./yap.sh"
    exit 1
fi

JAVAC=${JAVA_HOME:+$JAVA_HOME/bin/}javac
JAVA=${JAVA_HOME:+$JAVA_HOME/bin/}java

rm -rf out
$JAVAC -encoding UTF-8 --module-path "$MP" --add-modules javafx.controls -d out src/tasarim/*.java || exit 1
$JAVA -Djava.awt.headless=true --module-path "$MP" --add-modules javafx.controls -cp out \
    tasarim.Calistir ekranlar src/tasarim/stil.css "$@"
rm -rf out
