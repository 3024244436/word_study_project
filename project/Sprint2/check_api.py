"""Sprint 2 回归。仅在独立的本机测试库运行，创建两个临时账号。"""
import json
import secrets
import sys
from datetime import date, timedelta
from urllib.error import HTTPError
from urllib.request import build_opener, ProxyHandler, Request


def run(port):
    client = build_opener(ProxyHandler({}))
    results = []

    def call(path, method="GET", body=None, token=None, expected=200):
        headers = {"Content-Type": "application/json"}
        if token:
            headers["Authorization"] = "Bearer " + token
        req = Request(f"http://127.0.0.1:{port}/api/{path}",
                      data=json.dumps(body).encode() if body is not None else None,
                      method=method, headers=headers)
        try:
            response = client.open(req, timeout=12)
        except HTTPError as exc:
            response = exc
        with response:
            if response.status != expected:
                raise RuntimeError(f"{method} {path}: {response.status}, expected {expected}")
            raw = response.read()
            return json.loads(raw) if raw and expected == 200 else response.status

    def check(key, observed, expected):
        results.append({"id": key, "actual": observed, "expected": expected, "pass": observed == expected})

    def account():
        data = {"name": "s2" + secrets.token_hex(6), "password": "S2" + secrets.token_hex(10)}
        user = call("auth/register", "POST", data)
        login = call("auth/login", "POST", data)
        if not login["token"] or login["id"] != user["id"]:
            raise RuntimeError("Account mismatch")
        return login["token"]

    a, b = account(), account()
    check("AC-01", [bool(a), bool(b), a != b], [True]*3)
    check("AC-02", call("wordbooks", expected=401), 401)

    def own(path, method="GET", body=None, expected=200):
        return call(path, method, body, a, expected)

    def book():
        return next(x for x in own("wordbooks") if x["id"] == bid)

    def add(term, meaning):
        return own("words", "POST", {"wordbookId": bid, "term": term, "meaning": meaning})["id"]

    def quiz(query=""):
        return own(f"review/quiz?wordbookId={bid}" + query)

    def grade(wid, value):
        return own(f"review/{wid}?grade={value}", "POST")

    def limits(new, review):
        own("settings", "PUT", {"dailyNewLimit": new, "dailyReviewLimit": review})
        return own("settings")

    bid = own("wordbooks", "POST", {"name": "基础词汇", "dailyTarget": 10})["id"]
    item = book()
    check("AC-04", [item["name"], item["dailyTarget"], item["total"]], ["基础词汇", 10, 0])
    own(f"wordbooks/{bid}", "PUT", {"name": "阅读词汇", "dailyTarget": 15})
    item = book()
    check("AC-05", [item["name"], item["dailyTarget"]], ["阅读词汇", 15])
    oid = add("orbit", "轨道")
    path = f"words/{oid}"
    own(path, "PUT", {"meaning": "绕行"})
    check("AC-06", [own(path)["meaning"], book()["total"]], ["绕行", 1])
    check("AC-03", [call(path, token=b, expected=404),
                    call(path, "PUT", {"meaning": "修改"}, b, 404), own(path)["meaning"]],
          [404, 404, "绕行"])
    own(path, "DELETE")
    check("AC-07", [own(path, expected=404), book()["total"]], [404, 0])
    lid = add("lunar", "月球的")
    keep = own("wordbooks", "POST", {"name": "学习队列"})["id"]
    own(f"wordbooks/{bid}", "DELETE")
    books = [x["id"] for x in own("wordbooks")]
    check("AC-08", [bid in books, keep in books, own(f"words/{lid}", expected=404)], [False, True, 404])
    bid = keep

    check("DICT", (own("dict/lookup?term=orbit") or {}).get("translation"), "轨道")
    wid = add("orbit", "轨道")
    one = quiz()[0]
    check("SINGLE", [len(one["options"]), len(one["termOptions"])], [4, 4])
    batch = [{"term": t, "meaning": m} for t, m in
             [("sun", "太阳"), ("moon", "月亮"), ("earth", "地球"), (" ", "")]]
    result = own("words/batch", "POST", {"wordbookId": bid, "words": batch})
    check("BATCH", [result["added"], book()["total"]], [3, 4])
    questions = quiz()
    check("FOUR", [len(questions), all(q["fresh"] and len(set(q["options"])) == 4
          and len(set(q["termOptions"])) == 4 and q["meaning"] in q["options"]
          and q["term"] in q["termOptions"] for q in questions)], [4, True])
    check("DEFAULT", own("settings"), {"dailyNewLimit": 20, "dailyReviewLimit": 200})
    check("LIMIT", limits(1, 0), {"dailyNewLimit": 1, "dailyReviewLimit": 0})
    before = len(quiz())
    grades = [grade(wid, x) for x in ["good", "good", "again"]]
    check("LADDER", [x["intervalDays"] for x in grades], [1, 2, 0])
    check("WRONG", [grades[-1]["wrong"], grades[-1]["wrongCount"], grades[-1]["reps"]], [1, 1, 0])
    check("QUOTA", [before, len(quiz()), len(quiz("&extra=true"))], [1, 0, 4])
    wrong = quiz("&wrong=true")
    check("SPECIAL", [len(wrong), wrong[0]["id"] == wid if wrong else False], [1, True])
    good = grade(wid, "hard")
    check("RECOVER", [good["wrong"], good["intervalDays"], len(quiz("&wrong=true"))], [0, 1, 0])
    master = f"review/{wid}/master"
    marked = own(master, "POST")
    check("MASTER", [marked["mastered"], book()["mastered"]], [1, 1])
    reset = own(master, "DELETE")
    check("RESTORE", [reset["mastered"], reset["reps"], reset["intervalDays"], reset["dueDate"] == str(date.today())],
          [0, 0, 0, True])
    limits(20, 200)
    check("REQUEUE", wid in [q["id"] for q in quiz()], True)
    easy = grade(wid, "easy")
    check("EASY", [easy["reps"], easy["intervalDays"]], [2, 2])
    other = next(q["id"] for q in questions if q["id"] != wid)
    steps = [grade(other, "good") for _ in range(8)]
    check("GRADUATE", [[s["intervalDays"] for s in steps], steps[-1]["mastered"],
          all(s["dueDate"] == str(date.today()+timedelta(days=s["intervalDays"])) for s in steps)],
          [[1, 2, 4, 7, 15, 30, 60, 120], 1, True])
    check("CLAMP", limits(-1, 2001), {"dailyNewLimit": 0, "dailyReviewLimit": 2000})
    check("INVALID", own(f"review/{wid}?grade=invalid", "POST", expected=400), 400)
    return results


if __name__ == "__main__":
    rows = run(int(sys.argv[1]))
    print(json.dumps(rows, ensure_ascii=False, indent=2))
    sys.exit(0 if all(r["pass"] for r in rows) else 1)
