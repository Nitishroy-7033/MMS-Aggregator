#!/bin/bash

# Complete MMS Aggregator Ecosystem Setup Script
echo "🚀 Setting up Complete MMS Aggregator Ecosystem..."

# Build aggregator
echo "📦 Building MMS Aggregator..."
cd app
mvn clean package -DskipTests
if [ $? -ne 0 ]; then
    echo "❌ Aggregator build failed!"
    exit 1
fi
cd ..

# Build simulator
echo "📦 Building MM7 Simulator..."
cd simulator
mvn clean package -DskipTests
if [ $? -ne 0 ]; then
    echo "❌ Simulator build failed!"
    exit 1
fi
cd ..

# Start all services
echo "🐳 Starting all services with Docker Compose..."
docker-compose up --build -d

echo "⏳ Waiting for services to start..."
sleep 30

echo "✅ MMS Aggregator Ecosystem is ready!"
echo ""
echo "🌐 Access URLs:"
echo "   📱 MMS Aggregator Panel:    http://localhost:8081"
echo "   📡 AT&T Simulator:          http://localhost:8085"  
echo "   📡 Verizon Simulator:       http://localhost:8086"
echo "   📡 T-Mobile Simulator:      http://localhost:8087"
echo "   📡 Sprint Simulator:        http://localhost:8088"
echo ""
echo "📞 Test Numbers by Carrier:"
echo "   📱 AT&T:      1214xxxxxxx, 1469xxxxxxx, 1972xxxxxxx"
echo "   📱 Verizon:   1201xxxxxxx, 1202xxxxxxx, 1203xxxxxxx"  
echo "   📱 T-Mobile:  1206xxxxxxx, 1253xxxxxxx, 1425xxxxxxx"
echo "   📱 Sprint:    1316xxxxxxx, 1620xxxxxxx (Inactive)"
echo ""
echo "🔧 Management Commands:"
echo "   View logs:     docker-compose logs -f"
echo "   Stop all:      docker-compose down"
echo "   Restart:       docker-compose restart"
echo ""
echo "Happy testing! 🎉"
