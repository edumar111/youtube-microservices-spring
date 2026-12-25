#!/usr/bin/env bash
# Genera AYUDA_EPISODIO.md a partir de las ramas de un episodio y de sus notas.
#
#   scripts/episodios/generar_ayuda.sh t1_episodio_04_base t1_episodio_04_final > AYUDA_EPISODIO.md
#
# El objetivo y las pruebas salen de scripts/episodios/notas/<episodio>.md; el resto, de git diff.
set -euo pipefail

[ $# -eq 2 ] || { echo "Uso: $0 <rama_base> <rama_final>" >&2; exit 1; }
base=$1
final=$2
notas="$(cd "$(dirname "$0")" && pwd)/notas/${final%_final}.md"
[ -f "$notas" ] || { echo "No existe $notas" >&2; exit 1; }
cd "$(git rev-parse --show-toplevel)"

max_lineas=150
solo_codigo=(-- . ':(exclude)AYUDA_EPISODIO.md')

seccion() { awk -v s="## $1" '$0 == s {ver = 1; next} /^## / {ver = 0} ver' "$notas" | sed -e '/./,$!d'; }

lenguaje() {
  case $1 in
    *.java) echo java ;; *.xml) echo xml ;; *.yml|*.yaml) echo yaml ;; *.sql) echo sql ;;
    *.html) echo html ;; *.json) echo json ;; *.md) echo markdown ;; *.sh|mvnw) echo bash ;; *.py) echo python ;;
    *Dockerfile) echo dockerfile ;; *Makefile) echo makefile ;; *.properties|*.factories) echo properties ;; *) echo text ;;
  esac
}

cambios=$(git diff --no-renames --name-status "$base" "$final" "${solo_codigo[@]}")
lineas=$(git diff --no-renames --numstat "$base" "$final" "${solo_codigo[@]}")
de_estado() { printf '%s\n' "$cambios" | awk -F'\t' -v e="$1" '$1 == e {print $2}'; }

head -1 "$notas"
cat <<EOF

- Rama base: \`$base\`
- Rama final: \`$final\`

## Objetivo

$(seccion Objetivo)

> Los comentarios \`Ep. N\` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

\`\`\`bash
git checkout $base                    # el proyecto al empezar el video
git diff $base..$final                # todo lo que cambia
git checkout $final                   # el proyecto al terminar
\`\`\`

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
EOF
paste <(printf '%s\n' "$cambios") <(printf '%s\n' "$lineas") | awk -F'\t' '{
  e = $1 == "A" ? "nuevo" : $1 == "D" ? "eliminado" : "modificado"
  printf "| %s | `%s` | %s | %s |\n", e, $2, $3, $4 }'

if [ -n "$(de_estado M)" ]; then
  printf '\n## Código que se modifica\n'
  de_estado M | while IFS= read -r archivo; do
    printf '\n### `%s`\n\n````diff\n' "$archivo"
    git diff "$base" "$final" -- "$archivo" | sed '1,/^+++ /d'
    printf '````\n'
  done
fi

if [ -n "$(de_estado A)" ]; then
  printf '\n## Código nuevo\n'
  de_estado A | while IFS= read -r archivo; do
    printf '\n### `%s`\n\n' "$archivo"
    n=$(printf '%s\n' "$lineas" | awk -F'\t' -v a="$archivo" '$3 == a {print $1}')
    if [ "$n" = "-" ]; then
      printf 'Archivo binario. Está en la rama final.\n'
    elif [ "$n" -gt $max_lineas ]; then
      printf 'Tiene %s líneas. Para verlo completo:\n\n```bash\ngit show %s:%s\n```\n' "$n" "$final" "$archivo"
    else
      printf '````%s\n' "$(lenguaje "$archivo")"
      git show "$final:$archivo" | awk 1
      printf '````\n'
    fi
  done
fi

printf '\n## Probar\n\n'
seccion Probar
