#!/bin/bash

echo "(function (window) {" > env.js
echo "  window.__env__={" >> env.js
while read -r i; 
do
  if [ -z "$i" ]; then
    continue
  fi

  key=$(echo $i)
  if [[ -n "${!key}" ]]; then
    value="${!key}"
  else
    continue
  fi

  case "$value" in
    true|false)
      echo "$key: $value," >> env.js
      ;;
    *)
      echo "$key: '$value'," >> env.js
      ;;
  esac

done < .env

echo "  };" >> env.js
echo "})(this);" >> env.js