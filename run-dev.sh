#!/bin/bash
# SMC WebApp Local Startup Script (PostgreSQL)

# 1. Setup Environment Variables
echo "Configuring Local PostgreSQL environment..."
# !!! EDIT THESE TO MATCH YOUR LOCAL POSTGRES !!!
SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/smc_webapp"
SPRING_DATASOURCE_USERNAME="knx"
SPRING_DATASOURCE_PASSWORD="300402"

# 2. Start Backend (Spring Boot)
echo "Starting Backend (Spring Boot)..."
SPRING_DATASOURCE_URL="$SPRING_DATASOURCE_URL" \
SPRING_DATASOURCE_USERNAME="$SPRING_DATASOURCE_USERNAME" \
SPRING_DATASOURCE_PASSWORD="$SPRING_DATASOURCE_PASSWORD" \
./mvnw spring-boot:run &

# 3. Start Frontend (Vite)
echo "Starting Frontend (Vite)..."
if [ -d "frontend" ]; then
    cd frontend
    npm run dev &
    cd ..
else
    echo "Warning: frontend directory not found. Skipping FE start."
fi

echo ""
echo "All processes are starting!"
echo "Backend: http://localhost:8081"
echo "Frontend: http://localhost:5173"
echo ""
echo "Note: Make sure your local PostgreSQL is running and you have created the 'smc_webapp' database."
