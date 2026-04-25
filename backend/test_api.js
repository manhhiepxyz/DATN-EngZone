const http = require('http');

function post(path, data) {
    const postData = JSON.stringify(data);
    const options = {
        hostname: 'localhost',
        port: 8980,
        path: path,
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Content-Length': Buffer.byteLength(postData)
        }
    };

    const req = http.request(options, (res) => {
        let body = '';
        res.on('data', (chunk) => body += chunk);
        res.on('end', () => console.log(`${path} [${res.statusCode}]: ${body}`));
    });

    req.on('error', (e) => console.error(`Problem with request: ${e.message}`));
    req.write(postData);
    req.end();
}

post('/api/auth/user/login', { usernameOrEmail: 'admin', password: 'Admin@123456' });
post('/api/auth/user/register', { username: 'testuser2', email: 'test2@example.com', fullName: 'Test User', password: 'Password@123', confirmPassword: 'Password@123' });
