import argparse
import concurrent.futures
import json
import threading
import time
import urllib.error
import urllib.request
from collections import Counter


def call(base_url, path, method="GET"):
    request = urllib.request.Request(base_url.rstrip("/") + path, method=method)
    opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
    try:
        with opener.open(request, timeout=60) as response:
            return response.status, json.load(response)
    except urllib.error.HTTPError as error:
        return error.code, json.load(error)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--base-urls", nargs="+", default=["http://localhost:8080"])
    parser.add_argument("--product-id", type=int, default=1)
    parser.add_argument("--customers", type=int, default=100)
    args = parser.parse_args()
    if not 1 <= args.customers <= 200:
        parser.error("customers must be between 1 and 200")
    path = f"/api/products/{args.product_id}"
    before_status, before = call(args.base_urls[0], path)
    if before_status != 200:
        raise RuntimeError(before)
    barrier = threading.Barrier(args.customers)

    def purchase(index):
        barrier.wait(timeout=15)
        return call(args.base_urls[index % len(args.base_urls)], path + "/purchase", "POST")

    start = time.perf_counter()
    with concurrent.futures.ThreadPoolExecutor(max_workers=args.customers) as pool:
        results = list(pool.map(purchase, range(args.customers)))
    elapsed_ms = round((time.perf_counter() - start) * 1000, 2)
    status, after = call(args.base_urls[0], path)
    if status != 200:
        raise RuntimeError(after)
    counts = Counter(body.get("status", "ERROR") for code, body in results)
    order_ids = [body.get("orderId") for code, body in results if body.get("status") == "SUCCESS"]
    expected = min(before["quantity"], args.customers)
    summary = {"customers": args.customers, "stock_before": before["quantity"],
               "success": counts["SUCCESS"], "out_of_stock": counts["OUT_OF_STOCK"],
               "stock_after": after["quantity"], "elapsed_ms": elapsed_ms}
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    assert counts["SUCCESS"] == expected
    assert counts["OUT_OF_STOCK"] == args.customers - expected
    assert all((code == 200 and body.get("status") == "SUCCESS") or
               (code == 409 and body.get("status") == "OUT_OF_STOCK") for code, body in results)
    assert len(set(order_ids)) == expected and all(order_ids)
    assert after["quantity"] == before["quantity"] - expected


if __name__ == "__main__":
    main()
