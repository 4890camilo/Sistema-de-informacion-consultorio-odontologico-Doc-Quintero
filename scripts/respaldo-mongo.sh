#!/usr/bin/env sh
set -eu
DESTINO="${1:?Indique la carpeta de destino}"
BASE="${2:-docquintero}"
mkdir -p "$DESTINO"
ARCHIVO="$DESTINO/$BASE-$(date +%Y%m%d-%H%M).archive.gz"
docker compose exec -T mongo mongodump --db "$BASE" --archive --gzip > "$ARCHIVO"
echo "Respaldo creado: $ARCHIVO"
ls -1t "$DESTINO"/"$BASE"-*.archive.gz | tail -n +9 | xargs -r rm -f
