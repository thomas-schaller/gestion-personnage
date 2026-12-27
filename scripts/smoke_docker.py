"""Check the frontend and API routing of the local Compose stack."""

import json
import re
import sys
import urllib.error
import urllib.request

base = sys.argv[1].rstrip("/") if len(sys.argv) > 1 else "http://localhost:8088"


def request(path, payload=None):
    data = json.dumps(payload).encode() if payload is not None else None
    headers = {"Content-Type": "application/json"} if data is not None else {}
    with urllib.request.urlopen(
        urllib.request.Request(base + path, data=data, headers=headers), timeout=15
    ) as response:
        return response.headers.get_content_type(), response.read().decode()


def expect_error(path, status):
    try:
        request(path)
    except urllib.error.HTTPError as error:
        assert error.code == status, (path, error.code)
    else:
        raise AssertionError(f"{path}: expected HTTP {status}")


assert request("/health")[1].strip() == "ok"
content_type, index = request("/")
assert content_type == "text/html"
assert "<app-root" in index, "Angular application shell missing"
asset = re.search(r'<script[^>]+src="([^"]+\.js)"', index)
assert asset, "Angular JavaScript bundle missing"
assert request("/" + asset.group(1).lstrip("/"))[0] in (
    "application/javascript", "text/javascript"
)
content_type, discovery = request("/api/v1")
assert content_type == "application/json"
assert "systems" in json.loads(discovery)["links"]
content_type, rolls = request(
    "/api/v1/rolls", {"groups": [{"faces": 6, "quantity": 4, "modifier": 0}]}
)
assert content_type == "application/json"
result = json.loads(rolls)
group = result["groups"][0]
assert len(group["values"]) == 4 and all(1 <= die <= 6 for die in group["values"])
assert group["total"] == sum(group["values"]) == result["total"]
expect_error("/missing-bundle.js", 404)
expect_error("/api/v1/does-not-exist", 404)
print("Angular, API personnage, API dice et erreurs de routage : OK.")
