import sys, json, time
def read():
    n = 0
    while True:
        l = sys.stdin.buffer.readline()
        if not l: sys.exit(0)
        l = l.strip()
        if not l: break
        if l.lower().startswith(b'content-length:'): n = int(l.split(b':')[1])
    return json.loads(sys.stdin.buffer.read(n))
def send(m):
    b = json.dumps(m).encode()
    sys.stdout.buffer.write(b'Content-Length: %d\r\n\r\n' % len(b) + b); sys.stdout.buffer.flush()
while True:
    m = read()
    if m.get('method') == 'initialize':
        send({'jsonrpc':'2.0','id':m['id'],'result':{'capabilities':{'textDocumentSync':1,'hoverProvider':True},'serverInfo':{'name':'Crash Server'}}})
    elif m.get('method') == 'workspace/didChangeConfiguration':
        time.sleep(3)
        send({'jsonrpc':'2.0','method':'window/showDocumentX','params':{'last':'message before the crash'}})
        sys.exit(1)
    elif 'id' in m and 'method' in m:
        send({'jsonrpc':'2.0','id':m['id'],'result':None})
