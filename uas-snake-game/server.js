const express = require('express');
const path = require('path');

const app = express();
const PORT = 3000;

// 所有路由都返回 index.html（SPA 模式，处理 /callback 路由）
app.get('*', (req, res) => {
  res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

app.listen(PORT, () => {
  console.log(`🐍 贪吃蛇游戏已启动: http://localhost:${PORT}`);
  console.log(`🔗 OAuth2 回调地址: http://localhost:${PORT}/callback`);
});
