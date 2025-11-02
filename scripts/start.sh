#!/bin/bash
set -e

echo "🚀 Starting all containers..."
docker compose up -d postgres nginx backend frontend ngrok pgadmin

echo "⌛ Waiting for ngrok to be ready..."
while ! curl -s http://localhost:4040/api/tunnels > /dev/null 2>&1; do
  sleep 2
done

NGROK_URL=$(curl -s http://localhost:4040/api/tunnels | jq -r '.tunnels[0].public_url')
echo "🌐 Ngrok URL detected: $NGROK_URL"

# Create a temporary .env file with updated vars
cat > .env.ngrok <<EOF
BACKEND_PUBLIC_NGROK_URL="https://ununifiable-uncoagulative-epifania.ngrok-free.dev"
FRONTEND_PUBLIC_NGROK_URL="https://ununifiable-uncoagulative-epifania.ngrok-free.dev"
EOF

echo "📝 Generated .env.ngrok:"
cat .env.ngrok

# Restart backend/frontend containers with new env file
echo "🔁 Rebuilding backend/frontend with updated ngrok URL..."
docker compose --env-file .env.ngrok up -d --no-deps --build backend frontend

echo "✅ All services running with ngrok URL"
echo
rm .env.ngrok
