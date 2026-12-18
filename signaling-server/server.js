const { WebSocketServer } = require('ws');

const PORT = process.env.PORT || 8080;
const wss = new WebSocketServer({ port: PORT });

// Map<roomId, Set<WebSocket>>
const rooms = new Map();

function broadcast(roomId, sender, payload) {
  const peers = rooms.get(roomId);
  if (!peers) return;
  const raw = JSON.stringify(payload);
  for (const client of peers) {
    if (client !== sender && client.readyState === 1) {
      client.send(raw);
    }
  }
}

wss.on('connection', (ws) => {
  let joinedRoom = null;
  let senderName = 'Peer';

  ws.on('message', (data) => {
    let msg;
    try {
      msg = JSON.parse(data.toString());
    } catch {
      return;
    }

    const { type, roomId } = msg;
    if (!roomId) return;

    if (type === 'join') {
      joinedRoom = roomId;
      senderName = msg.senderName || 'Peer';
      if (!rooms.has(roomId)) rooms.set(roomId, new Set());
      const peers = rooms.get(roomId);
      peers.add(ws);
      console.log(`[join] room=${roomId} name=${senderName} count=${peers.size}`);

      // Trigger offer creation when a second peer joins
      if (peers.size >= 2) {
        broadcast(roomId, ws, {
          type: 'peer_joined',
          roomId,
          senderName
        });
      }
      return;
    }

    if (['offer', 'answer', 'ice', 'reaction', 'caption', 'leave'].includes(type)) {
      broadcast(roomId, ws, msg);
    }
  });

  ws.on('close', () => {
    if (!joinedRoom) return;
    const peers = rooms.get(joinedRoom);
    if (peers) {
      peers.delete(ws);
      broadcast(joinedRoom, ws, {
        type: 'leave',
        roomId: joinedRoom,
        senderName
      });
      if (peers.size === 0) rooms.delete(joinedRoom);
    }
    console.log(`[leave] room=${joinedRoom} name=${senderName}`);
  });
});

console.log(`FaceTime Clone signaling server listening on ws://0.0.0.0:${PORT}`);
