
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="ja">

<head>
    <meta charset="UTF-8">
    <title>人生ゲーム</title>

    <style>
        body {
            margin: 0;
            padding: 30px;
            background: #fffdf8;
            color: #333;
            font-family: "Hiragino Maru Gothic ProN",
                "Hiragino Sans", "Meiryo", sans-serif;
        }

        /* ルーレット全体 */
        .roulette-area {
            display: flex;
            flex-direction: column;
            align-items: center;
            margin-top: 30px;
        }

        .roulette {
            position: relative;
            width: 300px;
            height: 300px;
            margin-bottom: 32px;
        }

        /* 上に固定された矢印 */
        .pointer {
            position: absolute;
            top: -18px;
            left: 50%;
            transform: translateX(-50%);
            z-index: 2;
            border-left: 14px solid transparent;
            border-right: 14px solid transparent;
            border-top: 28px solid #333;
        }

        /* 回る円盤 */
        .wheel {
            position: relative;
            width: 100%;
            height: 100%;
            border: 3px solid #333;
            border-radius: 50%;
            box-shadow: 3px 3px 0 #333;
            transition: transform 4s cubic-bezier(0.17, 0.67, 0.12, 1);
        }

        .wheel span {
            position: absolute;
            left: 50%;
            top: 50%;
            font-size: 24px;
            font-weight: bold;
        }

        .result {
            height: 48px;
            margin-bottom: 16px;
            font-size: 36px;
            font-weight: bold;
        }

        .spin {
            width: 220px;
            padding: 20px 0;
            font-size: 22px;
            font-weight: bold;
            color: #333;
            background: #fffdf8;
            border: 3px solid #333;
            border-radius: 8px;
            box-shadow: 3px 3px 0 #333;
            cursor: pointer;
            transition: transform 0.1s, box-shadow 0.1s;
        }

        .spin:hover {
            background: #f0ece2;
        }

        .spin:active {
            transform: translate(3px, 3px);
            box-shadow: 0 0 0 #333;
        }

        .spin:disabled {
            opacity: 0.5;
            cursor: default;
        }

    </style>
</head>

<body>

    <h1>プレイヤー一覧</h1>

    <c:choose>
        <c:when test="${empty players}">
            <p>プレイヤーがいません</p>
        </c:when>

        <c:otherwise>
            <table border="1">
                <tr>
                    <th>id</th>
                    <th>名前</th>
                    <th>お金</th>
                    <th>マス</th>
                    <th>ターン</th>
                    <th>年齢</th>
                </tr>

                <c:forEach var="player" items="${players}">
                    <tr>
                        <td>${player.id}</td>
                        <td>${player.name}</td>
                        <td>${player.money}</td>
                        <td>${player.tileId}</td>
                        <td>${player.turn}</td>
                        <td>${player.age}</td>
                    </tr>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>

    <hr>

    <h1>人生ゲームのマス目</h1>

    <div>
        <c:forEach var="tile" items="${tiles}">
            <div style="border:1px solid black; padding:15px; margin:5px; display:inline-block;">
                <p>マス番号：${tile.tileId}</p>
                <p>${tile.tileName}</p>
                <p>種類：${tile.eventType}</p>
            </div>
        </c:forEach>
    </div>

    <hr>

    <h1>ルーレット</h1>

    <div class="roulette-area">

        <div class="roulette">
            <div class="pointer"></div>
            <div class="wheel" id="wheel"></div>
        </div>

        <div class="result" id="result"></div>

        <button type="button" class="spin" id="spin">
            回す
        </button>

    </div>

    <script>

        var N = 6;
        var SEG = 360 / N;
        var rot = 0;

        var wheel = document.getElementById("wheel");
        var resultEl = document.getElementById("result");
        var spinBtn = document.getElementById("spin");

        // 円盤の色分けと数字を作る
        var stops = [];

        for (var i = 0; i < N; i++) {

            var color = (i % 2 === 0) ? "#fffdf8" : "#e9e3d3";

            stops.push(
                color + " " + (i * SEG) + "deg " + ((i + 1) * SEG) + "deg"
            );

            var span = document.createElement("span");

            span.textContent = i + 1;

            var angle = (i + 0.5) * SEG;

            span.style.transform =
                "translate(-50%, -50%) rotate(" + angle + "deg) translateY(-110px)";

            wheel.appendChild(span);
        }

        wheel.style.background = "conic-gradient(" + stops.join(", ") + ")";

        // 回すボタン
        spinBtn.addEventListener("click", function () {

            spinBtn.disabled = true;
            resultEl.textContent = "";

            fetch("<%= request.getContextPath() %>/roulette", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded"
                },
                body: "id=1"
            })

            .then(function (res) {

                if (!res.ok) {
                    throw new Error("通信エラー");
                }

                return res.text();
            })

            .then(function (text) {

                var tile = parseInt(text, 10);

                if (isNaN(tile) || tile < 1 || tile > 6) {
                    throw new Error("出目が正しくありません");
                }

                spin(tile);
            })

            .catch(function (error) {

                console.error(error);

                resultEl.textContent = "エラーが発生しました";
                spinBtn.disabled = false;
            });

        });

        // 出目に合わせてルーレットを回す
        function spin(tile) {

    var targetMod =
        ((-(tile - 0.5) * SEG) % 360 + 360) % 360;

    var delta =
        ((targetMod - (rot % 360)) + 360) % 360;

    rot = rot + 360 * 5 + delta;

    // 回転アニメーションの開始前にイベント登録
    wheel.addEventListener("transitionend", function done(event) {

        // 円盤の回転が終了した場合だけ実行
        if (event.target !== wheel ||
            event.propertyName !== "transform") {
            return;
        }

        wheel.removeEventListener("transitionend", done);

        resultEl.textContent = tile;

        // 回転終了から1秒後にリロード
        setTimeout(function() {

            window.location.href =
                "<%= request.getContextPath() %>/maingame";

        }, 1000);

    });

    // 円盤を回転
    wheel.style.transform = "rotate(" + rot + "deg)";
}

    </script>

</body>
</html>
