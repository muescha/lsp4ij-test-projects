import sys,json
i,o=sys.stdin.buffer,sys.stdout.buffer
while True:
    n=0
    while True:
        l=i.readline()
        if not l: sys.exit()
        if l==b'\r\n': break
        if l.lower().startswith(b'content-length'): n=int(l.split(b':')[1])
    m=json.loads(i.read(n))
    if 'id' in m and 'method' in m:
        r={'capabilities':{'textDocumentSync':1}} if m['method']=='initialize' else None
        b=json.dumps({'jsonrpc':'2.0','id':m['id'],'result':r}).encode()
        o.write(b'Content-Length: %d\r\n\r\n'%len(b)+b); o.flush()
    if m.get('method')=='exit': sys.exit()
