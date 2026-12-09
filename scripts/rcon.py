#!/usr/bin/env python3
import os
import socket
import struct
import sys


def send_rcon(host: str, port: int, password: str, command: str) -> str:
    def pack_packet(req_id: int, ptype: int, body: str) -> bytes:
        payload = struct.pack("<ii", req_id, ptype) + body.encode("utf-8") + b"\x00\x00"
        return struct.pack("<i", len(payload)) + payload

    def recv_packet(sock: socket.socket) -> tuple[int, int, str]:
        raw_len = sock.recv(4)
        if len(raw_len) < 4:
            raise RuntimeError("Connection closed by RCON server")
        (length,) = struct.unpack("<i", raw_len)
        data = b""
        while len(data) < length:
            chunk = sock.recv(length - len(data))
            if not chunk:
                raise RuntimeError("Incomplete RCON packet")
            data += chunk
        req_id, ptype = struct.unpack("<ii", data[:8])
        body = data[8:-2].decode("utf-8", errors="replace")
        return req_id, ptype, body

    with socket.create_connection((host, port), timeout=10) as sock:
        sock.sendall(pack_packet(1, 3, password))  # SERVERDATA_AUTH = 3
        req_id, _, _ = recv_packet(sock)
        if req_id == -1:
            raise RuntimeError("RCON authentication failed (check MC_RCON_PASS)")

        sock.sendall(pack_packet(2, 2, command))  # SERVERDATA_EXECCOMMAND = 2
        _, _, response = recv_packet(sock)
        return response


if __name__ == "__main__":
    host = os.environ.get("MC_RCON_HOST", "")
    port = int(os.environ.get("MC_RCON_PORT", "25575"))
    password = os.environ.get("MC_RCON_PASS", "")
    cmd = " ".join(sys.argv[1:]).strip()
    if not host or not password or not cmd:
        print("Usage: MC_RCON_HOST=... MC_RCON_PASS=... python3 scripts/rcon.py <command>", file=sys.stderr)
        sys.exit(1)
    print(send_rcon(host, port, password, cmd))
