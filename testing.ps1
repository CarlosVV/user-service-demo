$body = @{
    username = "Carlos"
	password = "123456"
    email = "carlos@real.com"
    phone = "567890"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/v1/users" `
                  -Method Post `
                  -Body $body `
                  -ContentType "application/json"
				  
				  
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/users" -Method Get

Invoke-RestMethod -Uri "http://localhost:8080/api/v1/users/search?username=Carlos" -Method Get

try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/v1/users" -Method Post -Body $body -ContentType "application/json"
} catch {
    # This captures the JSON body from our GlobalExceptionHandler
    $_.Exception.Response.GetResponseStream() | ForEach-Object { 
        $reader = New-Object System.IO.StreamReader($_)
        $reader.ReadToEnd() | ConvertFrom-Json 
    }
}