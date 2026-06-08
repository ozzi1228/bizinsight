# --- Stage 1 : Build ---
FROM node:22-alpine AS build
WORKDIR /app

# 의존성 설치 (캐시 최적화)
COPY package*.json ./
RUN npm ci

# 소스 복사 후 빌드
COPY . .
RUN npm run build

# --- Stage 2 : Runtime ---
FROM nginx:alpine
EXPOSE 80

# 기본 nginx 설정 파일 완전히 제거
RUN rm -rf /etc/nginx/conf.d/*.conf

# 커스텀 nginx 설정 복사
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 정적 파일 배포
COPY --from=build /app/dist /usr/share/nginx/html