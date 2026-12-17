# -*- coding: utf-8 -*-
"""将 scripts/nginx-mall.conf 同步到 Docker VM 并 reload nginx。"""
from pathlib import Path

try:
    import paramiko
except ImportError:
    raise SystemExit("需要 paramiko: pip install paramiko")

HOST = "192.168.181.131"
USER = "root"
PASSWORD = "123456"
REMOTE = "/mydata/nginx/conf/conf.d/mall.conf"
LOCAL = Path(__file__).with_name("nginx-mall.conf")


def main():
    conf = LOCAL.read_text(encoding="utf-8")
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(HOST, username=USER, password=PASSWORD, timeout=15, allow_agent=False, look_for_keys=False)
    sftp = client.open_sftp()
    with sftp.file(REMOTE, "w") as f:
        f.write(conf)
    sftp.close()
    stdin, stdout, stderr = client.exec_command(
        "nginx -t 2>&1 || docker exec nginx nginx -t 2>&1; "
        "nginx -s reload 2>&1 || docker exec nginx nginx -s reload 2>&1; "
        "echo SYNC_DONE",
        timeout=30,
    )
    out = stdout.read().decode("utf-8", "ignore")
    err = stderr.read().decode("utf-8", "ignore")
    print(out)
    if err.strip():
        print("stderr:", err)
    client.close()
    print("uploaded", REMOTE)


if __name__ == "__main__":
    main()
