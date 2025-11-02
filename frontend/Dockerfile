
FROM node:18-alpine AS base
WORKDIR /app
COPY package*.json ./

RUN npm ci

# ---------------------
# ② Development stage
# ---------------------
FROM base AS development
WORKDIR /app
COPY . .
EXPOSE 3000
CMD ["npm", "run", "dev"]

# ---------------------
# ③ Production stage
# ---------------------
FROM base AS production
WORKDIR /app
COPY . .
RUN npm run build
EXPOSE 3000
CMD ["npm", "start"]
