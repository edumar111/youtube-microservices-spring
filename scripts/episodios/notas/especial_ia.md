# Especial — Asistente de compras con Spring AI

## Objetivo

Añadir `assistant`, que combina Claude con herramientas que consultan el catálogo real y las ofrece también por MCP. Kong lo
publica en `/assistant`. Sin clave de Anthropic arranca igual y responde que está desactivado.

## Probar

```bash
cp .env.example .env                               # con LLM_ENABLED=false no hace falta clave
docker compose -f docker-compose.all.yml -f docker-compose.assistant.yml up --build -d
curl -H 'Content-Type: application/json' -d '{"message":"¿Qué teclados tienes?"}' \
  http://localhost:8000/assistant/chat
docker compose -f docker-compose.all.yml -f docker-compose.assistant.yml down -v
```

Resultado esperado: con `LLM_ENABLED=false`, el aviso de que el asistente está desactivado. Con `LLM_ENABLED=true` y una
`ANTHROPIC_API_KEY` válida, una respuesta con productos del catálogo.
