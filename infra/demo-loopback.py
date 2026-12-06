"""Mac host fallback: python3 infra/demo-loopback.py (Ctrl-C to stop)."""

import socketserver
import subprocess
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
# No request data enters the shell command. Bound each exec's lifetime even
# if a client disappears while the app is waiting for another HTTP request.
BRIDGE = ('exec 4<&0 3<>/dev/tcp/127.0.0.1/18080 || exit 1; '
          'cat <&4 >&3 & writer=$!; trap "kill $writer 2>/dev/null" EXIT; '
          'cat <&3')


class Relay(socketserver.BaseRequestHandler):
    def handle(self):
        subprocess.run(
            ['docker', '--context', 'desktop-linux', 'compose', 'exec', '-T',
             'app', 'timeout', '120', 'bash', '-c', BRIDGE],
            cwd=ROOT, stdin=self.request, stdout=self.request,
        )


if __name__ == '__main__':
    with socketserver.ThreadingTCPServer(('127.0.0.1', 18080), Relay) as server:
        server.daemon_threads = True
        server.serve_forever()
