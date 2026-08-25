// 商品登録
async function createProduct() {

    const productCode =
        document.getElementById(
            "productCode"
        ).value;

    const productName =
        document.getElementById(
            "productName"
        ).value;

    const quantity =
        Number(
            document.getElementById(
                "initialQuantity"
            ).value
        );

    const response =
        await fetch("/api/products", {

            method: "POST",

            headers: {
                "Content-Type":
                    "application/json"
            },

            body: JSON.stringify({
                productCode,
                productName,
                quantity
            })
        });

    if (!response.ok) {

        const message =
            await response.text();

        alert(message);

        return;
    }

    alert("商品を登録しました");

    // 入力欄をクリア
    document.getElementById("productCode").value = "";
    document.getElementById("productName").value = "";
    document.getElementById("initialQuantity").value = "";

    loadProducts();
    loadTransactions();
}


// 商品一覧取得
async function loadProducts() {

    const response =
        await fetch("/api/products");

    const products =
        await response.json();

    const table =
        document.getElementById(
            "productTable"
        );

    table.innerHTML = "";

    products.forEach(product => {

        const row =
            document.createElement("tr");

        row.innerHTML = `
            <td>${product.id}</td>
            <td>${product.productCode}</td>
            <td>${product.productName}</td>
            <td>${product.quantity}</td>
            <td>
                <button
                    onclick="deleteProduct('${product.productCode}')">
                    削除
                </button>
            </td>
        `;

        table.appendChild(row);
    });
}


// 商品削除
async function deleteProduct(productCode) {

    // 削除確認
    const result =
        confirm(
            `商品コード「${productCode}」を削除しますか？\n\n` +
            `この商品の入出庫履歴もすべて削除されます。`
        );

    // キャンセルした場合
    if (!result) {
        return;
    }

    const response =
        await fetch(
            `/api/products/${productCode}`,
            {
                method: "DELETE"
            }
        );

    if (!response.ok) {

        const message =
            await response.text();

        alert(message);

        return;
    }

    alert("商品を削除しました");

    // 商品一覧を更新
    loadProducts();

    // 入出庫履歴も更新
    loadTransactions();
}


// 入庫
async function stockIn() {

    const productCode =
        document.getElementById(
            "stockInCode"
        ).value;

    const quantity =
        Number(
            document.getElementById(
                "stockInQuantity"
            ).value
        );

    const response =
        await fetch(
            `/api/products/${productCode}/in`,
            {

                method: "POST",

                headers: {
                    "Content-Type":
                        "application/json"
                },

                body: JSON.stringify({
                    quantity
                })
            }
        );

    if (!response.ok) {

        alert(await response.text());

        return;
    }

    alert("入庫しました");

    // 入力欄をクリア
    document.getElementById("stockInCode").value = "";
    document.getElementById("stockInQuantity").value = "";

    loadProducts();
    loadTransactions();
}


// 出庫
async function stockOut() {

    const productCode =
        document.getElementById(
            "stockOutCode"
        ).value;

    const quantity =
        Number(
            document.getElementById(
                "stockOutQuantity"
            ).value
        );

    const response =
        await fetch(
            `/api/products/${productCode}/out`,
            {

                method: "POST",

                headers: {
                    "Content-Type":
                        "application/json"
                },

                body: JSON.stringify({
                    quantity
                })
            }
        );

    if (!response.ok) {

        alert(await response.text());

        return;
    }

    alert("出庫しました");

    // 入力欄をクリア
    document.getElementById("stockOutCode").value = "";
    document.getElementById("stockOutQuantity").value = "";

    loadProducts();
    loadTransactions();
}


// 入出庫履歴
async function loadTransactions() {

    const response =
        await fetch(
            "/api/transactions"
        );

    const transactions =
        await response.json();

    const table =
        document.getElementById(
            "transactionTable"
        );

    table.innerHTML = "";

    transactions.forEach(transaction => {

        const row =
            document.createElement("tr");

        const type =
            transaction.transactionType === "IN"
                ? "入庫"
                : "出庫";

        row.innerHTML = `
            <td>${transaction.createdAt}</td>
            <td>${transaction.product.productCode}</td>
            <td>${transaction.product.productName}</td>
            <td>${type}</td>
            <td>${transaction.quantity}</td>
        `;

        table.appendChild(row);
    });
}


// ページ読み込み時
window.onload = function() {

    // 商品一覧を読み込む
    loadProducts();

    // 入出庫履歴を読み込む
    loadTransactions();
};