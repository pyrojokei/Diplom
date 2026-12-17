FROM node:22-alpine
WORKDIR /opt/app
COPY package*.json ./
RUN npm ci --omit=dev
COPY . .
EXPOSE 9999
CMD ["npm", "start"]
