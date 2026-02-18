$ErrorActionPreference = "Stop"

function Test-Port {
    param([int]$port)
    $tcp = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue
    return $tcp -ne $null
}

Write-Host "Waiting for application to start on port 8080..."
$retries = 30
while ($retries -gt 0) {
    if (Test-Port 8080) {
        Write-Host "Application is UP!"
        break
    }
    Start-Sleep -Seconds 2
    $retries--
}

if ($retries -eq 0) {
    Write-Host "Application failed to start."
    exit 1
}

# 1. Add Orders
Write-Host "`n1. Adding Orders..."
$ordersJson = '{
  "orders": [
    {
      "orderId": "ORD001",
      "latitude": 12.9716,
      "longitude": 77.5946,
      "address": "MG Road, Bangalore",
      "packageWeight": 10,
      "priority": "HIGH"
    },
    {
      "orderId": "ORD002",
      "latitude": 13.0827,
      "longitude": 80.2707,
      "address": "Anna Salai, Chennai",
      "packageWeight": 20,
      "priority": "MEDIUM"
    }
  ]
}'
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/dispatch/orders" -Method Post -Body $ordersJson -ContentType "application/json"
Write-Host "Response: $($response | ConvertTo-Json -Depth 5)"

# 2. Add Vehicles
Write-Host "`n2. Adding Vehicles..."
$vehiclesJson = '{
  "vehicles": [
    {
      "vehicleId": "VEH001",
      "capacity": 100,
      "currentLatitude": 12.9716,
      "currentLongitude": 77.6413,
      "currentAddress": "Indiranagar, Bangalore"
    }
  ]
}'
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/dispatch/vehicles" -Method Post -Body $vehiclesJson -ContentType "application/json"
Write-Host "Response: $($response | ConvertTo-Json -Depth 5)"

# 3. Get Plan
Write-Host "`n3. Getting Dispatch Plan..."
$plan = Invoke-RestMethod -Uri "http://localhost:8080/api/dispatch/plan" -Method Get
Write-Host "Dispatch Plan:"
Write-Host ($plan | ConvertTo-Json -Depth 10)
