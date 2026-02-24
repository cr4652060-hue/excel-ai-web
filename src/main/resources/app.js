const fileEl = document.getElementById('file');
const sheetEl = document.getElementById('sheet');
const goalEl  = document.getElementById('goal');
const outEl   = document.getElementById('out');
const goBtn   = document.getElementById('go');

goBtn.onclick = async () => {
    const f = fileEl.files[0];
    if (!f) { outEl.textContent = "请先选择Excel文件"; return; }

    outEl.textContent = "分析中，请稍等…";

    const form = new FormData();
    form.append("file", f);
    if (sheetEl.value) form.append("sheet", sheetEl.value);
    if (goalEl.value) form.append("goal", goalEl.value);

    const resp = await fetch("/api/analyze", { method: "POST", body: form });
    if (!resp.ok) {
        outEl.textContent = "请求失败：" + resp.status + "（可能需要BasicAuth）";
        return;
    }
    const json = await resp.json();
    outEl.textContent = json.report || "无输出";
};