const form = document.querySelector("#barcode-form");
const input = document.querySelector("#barcode-input");
const typeSelect = document.querySelector("#barcode-type");
const inputLabel = document.querySelector("#input-label");
const inputHint = document.querySelector("#input-hint");
const formatHint = document.querySelector("#format-hint");
const count = document.querySelector("#character-count");
const submitButton = document.querySelector("#submit-button");
const submitLabel = document.querySelector("#submit-label");
const formMessage = document.querySelector("#form-message");
const stage = document.querySelector("#barcode-stage");
const resultDetails = document.querySelector("#result-details");
const decodeResult = document.querySelector("#decode-result");
const downloadButton = document.querySelector("#download-button");
const printButton = document.querySelector("#print-button");
const copyButton = document.querySelector("#copy-button");
const copyDecodedButton = document.querySelector("#copy-decoded-button");
const modeButtons = [...document.querySelectorAll("[data-mode]")];
const languageSelect = document.querySelector("#language-select");

const formatDescriptions = {
    CODE39: "format39Hint",
    CODE93: "format93Hint",
    CODE11: "format11Hint"
};

let mode = "encode";
let currentPattern = "";
let currentValue = "";

function resetResults() {
    currentPattern = "";
    currentValue = "";
    resultDetails.hidden = true;
    decodeResult.hidden = true;
    downloadButton.disabled = true;
    printButton.disabled = true;

    const empty = document.createElement("div");
    empty.className = "empty-preview";
    const icon = document.createElement("div");
    icon.className = "empty-icon";
    icon.setAttribute("aria-hidden", "true");
    icon.textContent = "▥";
    const title = document.createElement("p");
    title.textContent = window.i18n.t(mode === "encode" ? "emptyEncodeTitle" : "emptyDecodeTitle");
    const hint = document.createElement("span");
    hint.textContent = window.i18n.t(mode === "encode" ? "emptyEncodeHint" : "emptyDecodeHint");
    empty.append(icon, title, hint);
    stage.replaceChildren(empty);
}

function updateMode(nextMode) {
    mode = nextMode;
    const isEncoding = mode === "encode";
    modeButtons.forEach((button) => {
        const active = button.dataset.mode === mode;
        button.classList.toggle("is-active", active);
        button.setAttribute("aria-pressed", String(active));
    });
    inputLabel.textContent = window.i18n.t(isEncoding ? "inputText" : "patternText");
    input.name = isEncoding ? "value" : "pattern";
    input.placeholder = window.i18n.t(isEncoding ? "placeholderText" : "placeholderPattern");
    inputHint.textContent = isEncoding
        ? typeSelect.value === "CODE11"
            ? window.i18n.t("inputHintCode11")
            : window.i18n.t("inputHintAscii")
        : window.i18n.t("inputHintDecode");
    submitLabel.textContent = window.i18n.t(isEncoding ? "submitEncode" : "submitDecode");
    document.querySelector("#preview-title").textContent = window.i18n.t(isEncoding ? "previewGood" : "previewDecode");
    resetResults();
    formMessage.textContent = "";
    updateCount();
}

function updateCount() {
    count.textContent = `${input.value.length} / 2048`;
}

function appendSvgElement(parent, name, attributes, text) {
    const element = document.createElementNS("http://www.w3.org/2000/svg", name);
    Object.entries(attributes).forEach(([key, value]) => element.setAttribute(key, value));
    if (text !== undefined) element.textContent = text;
    parent.append(element);
    return element;
}

function createBarcodeSvg(pattern, label) {
    const quietZone = 18;
    const barHeight = 78;
    const viewWidth = pattern.length + quietZone * 2;
    const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
    svg.setAttribute("xmlns", "http://www.w3.org/2000/svg");
    svg.setAttribute("viewBox", `0 0 ${viewWidth} 112`);
    svg.setAttribute("width", String(viewWidth));
    svg.setAttribute("height", "112");
    svg.setAttribute("role", "img");
    svg.setAttribute("aria-label", `Codi de barres: ${label}`);
    appendSvgElement(svg, "rect", {
        x: "0", y: "0", width: String(viewWidth), height: "112", fill: "#ffffff"
    });

    let position = 0;
    while (position < pattern.length) {
        let end = position + 1;
        while (end < pattern.length && pattern[end] === pattern[position]) end++;
        if (pattern[position] === "█") {
            appendSvgElement(svg, "rect", {
                x: String(position + quietZone),
                y: "8",
                width: String(end - position),
                height: String(barHeight),
                fill: "#17212b",
                "shape-rendering": "crispEdges"
            });
        }
        position = end;
    }

    appendSvgElement(svg, "text", {
        x: String(viewWidth / 2),
        y: "103",
        "text-anchor": "middle",
        "font-family": "Arial, sans-serif",
        "font-size": "12",
        fill: "#17212b"
    }, label);
    return svg;
}

function renderBarcode(pattern, value) {
    currentPattern = pattern;
    currentValue = value;
    stage.replaceChildren(createBarcodeSvg(pattern, value));
    document.querySelector("#result-value").textContent = value || window.i18n.t("emptyValue");
    document.querySelector("#pattern-summary").textContent =
        `${typeSelect.options[typeSelect.selectedIndex].text.split("·")[0].trim()} · ${pattern.length} mòduls`;
    resultDetails.hidden = false;
    decodeResult.hidden = true;
    downloadButton.disabled = false;
    printButton.disabled = false;
}

function renderDecodedValue(value) {
    currentPattern = "";
    currentValue = value;
    stage.replaceChildren();
    document.querySelector("#decoded-value").textContent = value || window.i18n.t("emptyValue");
    resultDetails.hidden = true;
    decodeResult.hidden = false;
    downloadButton.disabled = true;
    printButton.disabled = true;
}

async function submitForm(event) {
    event.preventDefault();
    formMessage.textContent = "";
    resetResults();
    submitButton.disabled = true;

    const isEncoding = mode === "encode";
    const data = new URLSearchParams({
        type: typeSelect.value,
        [isEncoding ? "value" : "pattern"]: input.value
    });

    try {
        const response = await fetch(isEncoding ? "/api/encode" : "/api/decode", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
            body: data
        });
        const result = await response.json();
        if (!response.ok) throw new Error(result.error || window.i18n.t("requestFailed"));
        if (isEncoding) {
            renderBarcode(result.pattern, result.value);
        } else {
            renderDecodedValue(result.value);
        }
        formMessage.textContent = "";
    } catch (error) {
        formMessage.textContent = error instanceof Error
            ? error.message
            : window.i18n.t("connectionFailed");
    } finally {
        submitButton.disabled = false;
    }
}

async function copyText(value, button, originalLabel) {
    try {
        await navigator.clipboard.writeText(value);
        button.textContent = window.i18n.t("copied");
        window.setTimeout(() => { button.textContent = originalLabel; }, 1400);
    } catch {
        formMessage.textContent = window.i18n.t("clipboardFailed");
    }
}

function downloadSvg() {
    if (!currentPattern || mode !== "encode") return;
    const svg = createBarcodeSvg(currentPattern, currentValue);
    const contents = new XMLSerializer().serializeToString(svg);
    const url = URL.createObjectURL(new Blob([contents], { type: "image/svg+xml;charset=utf-8" }));
    const link = document.createElement("a");
    link.href = url;
    link.download = `barcode-${typeSelect.value.toLowerCase()}.svg`;
    document.body.append(link);
    link.click();
    link.remove();
    window.setTimeout(() => URL.revokeObjectURL(url), 1000);
}

modeButtons.forEach((button) => {
    button.addEventListener("click", () => updateMode(button.dataset.mode));
});

typeSelect.addEventListener("change", () => {
    formatHint.textContent = window.i18n.t(formatDescriptions[typeSelect.value]);
    resetResults();
    formMessage.textContent = "";
    if (mode === "encode") {
        inputHint.textContent = typeSelect.value === "CODE11"
            ? window.i18n.t("inputHintCode11")
            : window.i18n.t("inputHintAscii");
    }
});

input.addEventListener("input", updateCount);
form.addEventListener("submit", submitForm);
downloadButton.addEventListener("click", downloadSvg);
printButton.addEventListener("click", () => window.print());
copyButton.addEventListener("click", () =>
    copyText(currentPattern, copyButton, window.i18n.t("copyPattern")));
copyDecodedButton.addEventListener("click", () =>
    copyText(currentValue, copyDecodedButton, window.i18n.t("copyText")));

if (languageSelect) {
    languageSelect.value = window.i18n.getLanguage();
    languageSelect.addEventListener("change", () => window.i18n.setLanguage(languageSelect.value));
    document.addEventListener("languagechange", () => {
        languageSelect.value = window.i18n.getLanguage();
        formatHint.textContent = window.i18n.t(formatDescriptions[typeSelect.value]);
        updateMode(mode);
    });
}

input.value = "HELLO WORLD";
updateCount();
form.requestSubmit();
