Pour exécuter le jar : java -jar Jeu.jar

Si vous ne voyez pas les émojies dans le terminal, exécutez cette commande :

```bash
cd ~/.local/share/fonts
apt-get download fonts-noto-color-emoji
dpkg-deb -x fonts-noto-color-emoji*.deb temp_emoji
mv temp_emoji/usr/share/fonts/truetype/noto/NotoColorEmoji.ttf .
rm -rf temp_emoji fonts-noto-color-emoji*.deb
fc-cache -f -v
```
Cette commande fonctionne uniquement sur Ubuntu. Elle extrait le paquet officiel d'Ubuntu.  