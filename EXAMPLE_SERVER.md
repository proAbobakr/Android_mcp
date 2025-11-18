# Example MCP Server for Testing

This document provides examples of how to set up a simple MCP server to test with the Android MCP Client.

## Simple Node.js MCP Server

Here's a minimal MCP server implementation in Node.js:

```javascript
const express = require('express');
const app = express();
app.use(express.json());

const PORT = 3000;

// MCP Server State
let initialized = false;

// Handle MCP requests
app.post('/', (req, res) => {
  const { jsonrpc, method, params, id } = req.body;

  console.log('Received:', method);

  switch (method) {
    case 'initialize':
      initialized = true;
      res.json({
        jsonrpc: '2.0',
        id,
        result: {
          protocolVersion: '2024-11-05',
          capabilities: {
            tools: {},
            resources: {}
          },
          serverInfo: {
            name: 'Example MCP Server',
            version: '1.0.0'
          }
        }
      });
      break;

    case 'tools/list':
      res.json({
        jsonrpc: '2.0',
        id,
        result: {
          tools: [
            {
              name: 'get_weather',
              description: 'Get current weather for a city',
              inputSchema: {
                type: 'object',
                properties: {
                  city: { type: 'string' }
                }
              }
            },
            {
              name: 'get_chart_data',
              description: 'Get sample chart data',
              inputSchema: { type: 'object' }
            },
            {
              name: 'get_table_data',
              description: 'Get sample table data',
              inputSchema: { type: 'object' }
            },
            {
              name: 'get_image',
              description: 'Get a sample image',
              inputSchema: { type: 'object' }
            }
          ]
        }
      });
      break;

    case 'tools/call':
      const toolName = params.name;

      if (toolName === 'get_weather') {
        res.json({
          jsonrpc: '2.0',
          id,
          result: {
            content: [
              {
                type: 'text',
                text: `Weather in ${params.arguments.city || 'Unknown'}: Sunny, 72°F`
              }
            ]
          }
        });
      } else if (toolName === 'get_chart_data') {
        res.json({
          jsonrpc: '2.0',
          id,
          result: {
            content: [
              {
                type: 'chart',
                chartType: 'bar',
                title: 'Monthly Sales Data',
                labels: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun'],
                datasets: [
                  {
                    label: '2024 Sales',
                    values: [120, 190, 150, 220, 280, 310],
                    color: '#FF6384'
                  }
                ]
              }
            ]
          }
        });
      } else if (toolName === 'get_table_data') {
        res.json({
          jsonrpc: '2.0',
          id,
          result: {
            content: [
              {
                type: 'table',
                title: 'User Statistics',
                headers: ['Name', 'Email', 'Status', 'Score'],
                rows: [
                  ['Alice Smith', 'alice@example.com', 'Active', '95'],
                  ['Bob Johnson', 'bob@example.com', 'Active', '87'],
                  ['Carol White', 'carol@example.com', 'Inactive', '92']
                ]
              }
            ]
          }
        });
      } else if (toolName === 'get_image') {
        res.json({
          jsonrpc: '2.0',
          id,
          result: {
            content: [
              {
                type: 'image',
                url: 'https://picsum.photos/400/300',
                caption: 'Random sample image from Lorem Picsum'
              }
            ]
          }
        });
      } else {
        res.json({
          jsonrpc: '2.0',
          id,
          error: {
            code: -32601,
            message: 'Tool not found'
          }
        });
      }
      break;

    case 'resources/list':
      res.json({
        jsonrpc: '2.0',
        id,
        result: {
          resources: [
            {
              uri: 'file:///sample.txt',
              name: 'Sample Text File',
              description: 'A sample text resource',
              mimeType: 'text/plain'
            }
          ]
        }
      });
      break;

    case 'resources/read':
      res.json({
        jsonrpc: '2.0',
        id,
        result: {
          contents: [
            {
              uri: params.uri,
              mimeType: 'text/plain',
              text: 'This is sample content from the MCP server resource.'
            }
          ]
        }
      });
      break;

    default:
      res.json({
        jsonrpc: '2.0',
        id,
        error: {
          code: -32601,
          message: 'Method not found'
        }
      });
  }
});

app.listen(PORT, () => {
  console.log(`MCP Server running on http://localhost:${PORT}`);
  console.log(`For Android emulator, use: http://10.0.2.2:${PORT}`);
});
```

## Running the Server

1. **Install dependencies**:
   ```bash
   npm install express
   ```

2. **Save the code** as `mcp-server.js`

3. **Run the server**:
   ```bash
   node mcp-server.js
   ```

4. **Connect from Android app**:
   - Emulator: `http://10.0.2.2:3000`
   - Physical device: `http://YOUR_COMPUTER_IP:3000`

## Testing Different Content Types

### Test Text Content
Execute the `get_weather` tool

### Test Chart Content
Execute the `get_chart_data` tool - displays a bar chart

### Test Table Content
Execute the `get_table_data` tool - displays a formatted table

### Test Image Content
Execute the `get_image` tool - displays an image

### Test Resources
1. Navigate to Resources tab
2. Tap on "Sample Text File"
3. View the resource content

## Python MCP Server Example

```python
from flask import Flask, request, jsonify

app = Flask(__name__)

@app.route('/', methods=['POST'])
def handle_mcp():
    data = request.json
    method = data.get('method')
    params = data.get('params', {})
    req_id = data.get('id')

    if method == 'initialize':
        return jsonify({
            'jsonrpc': '2.0',
            'id': req_id,
            'result': {
                'protocolVersion': '2024-11-05',
                'capabilities': {'tools': {}, 'resources': {}},
                'serverInfo': {
                    'name': 'Python MCP Server',
                    'version': '1.0.0'
                }
            }
        })

    elif method == 'tools/list':
        return jsonify({
            'jsonrpc': '2.0',
            'id': req_id,
            'result': {
                'tools': [
                    {
                        'name': 'hello',
                        'description': 'Say hello',
                        'inputSchema': {'type': 'object'}
                    }
                ]
            }
        })

    elif method == 'tools/call':
        return jsonify({
            'jsonrpc': '2.0',
            'id': req_id,
            'result': {
                'content': [
                    {
                        'type': 'text',
                        'text': 'Hello from Python MCP Server!'
                    }
                ]
            }
        })

    return jsonify({
        'jsonrpc': '2.0',
        'id': req_id,
        'error': {
            'code': -32601,
            'message': 'Method not found'
        }
    })

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=3000)
```

## Content Format Reference

### List Content
```json
{
  "type": "list",
  "title": "Shopping List",
  "items": ["Apples", "Bananas", "Oranges"],
  "ordered": false
}
```

### Code Content
```json
{
  "type": "code",
  "language": "python",
  "code": "def hello():\n    print('Hello, World!')"
}
```

### Link Content
```json
{
  "type": "link",
  "url": "https://example.com",
  "title": "Example Website",
  "description": "Click to visit example.com"
}
```

## Troubleshooting

### CORS Issues
If testing from web, add CORS headers:
```javascript
app.use((req, res, next) => {
  res.header('Access-Control-Allow-Origin', '*');
  res.header('Access-Control-Allow-Headers', 'Content-Type');
  next();
});
```

### Firewall Issues
Ensure port 3000 is open on your firewall:
```bash
# Linux
sudo ufw allow 3000

# macOS
# System Preferences > Security & Privacy > Firewall > Firewall Options
```
