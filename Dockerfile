FROM node:22-alpine AS frontend
WORKDIR /frontend
COPY carechoice-frontend/package*.json ./
RUN npm ci
COPY carechoice-frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-25 AS backend
WORKDIR /backend
COPY carechoice-backend/pom.xml ./
COPY carechoice-backend/src ./src
COPY --from=frontend /frontend/dist ./src/main/resources/static
RUN mvn -B -DskipTests package

FROM eclipse-temurin:25-jre-noble
WORKDIR /app
COPY --from=backend /backend/target/carechoice-backend-0.0.1-SNAPSHOT.jar /app/app.jar
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=50.0 -XX:InitialRAMPercentage=10.0 -XX:MaxMetaspaceSize=150m -XX:+UseSerialGC"
EXPOSE 10000
ENTRYPOINT ["java","-jar","/app/app.jar"]
