(function () {
    const translations = {
        ca: {
            metaDescription: "Genera, descodifica i exporta codis de barres Code 11, Code 39 i Code 93.",
            title: "Barcode Studio — crea codis de barres",
            brandAria: "Barcode Studio, inici",
            privateNote: "Privada · Sense compte",
            eyebrow: "CODIS CLARS. FEINA FÀCIL.",
            heading: "Tot comença amb una línia.",
            intro: "Crea codis de barres, comprova'n el contingut i exporta'ls en segons.",
            workspaceAria: "Eina de codis de barres",
            stepWorkspace: "EL TEU ESPAI DE TREBALL",
            whatToDo: "Què vols fer?",
            encode: "Crear codi",
            decode: "Llegir codi",
            format: "FORMAT",
            code39: "versàtil",
            code93: "compacte",
            code11: "numèric",
            format39Hint: "Ideal per a etiquetes, inventari i ús general.",
            format93Hint: "Més compacte, amb comprovació interna de dades.",
            format11Hint: "Pensat per a identificadors numèrics i guions.",
            inputText: "EL TEU TEXT",
            patternText: "PATRÓ DEL CODI",
            placeholderText: "Escriu alguna cosa interessant...",
            placeholderPattern: "Enganxa aquí el patró: barres █ i espais",
            inputHintAscii: "ASCII fins a 127 caràcters. Les minúscules també funcionen.",
            inputHintCode11: "Per a un codi complet, inclou els asteriscs d'inici i final: *12345*.",
            inputHintDecode: "Enganxa la seqüència de barres i espais generada per aquest format.",
            submitEncode: "Genera el meu codi",
            submitDecode: "Descodifica el patró",
            previewStep: "PREVISUALITZACIÓ",
            previewGood: "Ja té bona pinta.",
            previewDecode: "Què hi diu?",
            live: "EN DIRECTE",
            emptyEncodeTitle: "El teu codi apareixerà aquí",
            emptyEncodeHint: "Escriu un text i prem «Genera el meu codi»",
            emptyDecodeTitle: "El text descodificat apareixerà aquí",
            emptyDecodeHint: "Enganxa un patró de barres i prem «Descodifica el patró»",
            encodedContent: "CONTINGUT CODIFICAT",
            decodedContent: "TEXT DESCODIFICAT",
            copyPattern: "Copia el patró",
            copyText: "Copia el text",
            copied: "Copiat!",
            emptyValue: "(text buit)",
            requestFailed: "La sol·licitud ha fallat.",
            connectionFailed: "No s'ha pogut connectar amb l'aplicació.",
            clipboardFailed: "No s'ha pogut accedir al porta-retalls.",
            downloadSvg: "Descarrega SVG",
            print: "Imprimeix",
            vector: "Vectorial i escalable",
            printReady: "Preparat per imprimir",
            formatsStrip: "TRIA EL TEU FORMAT",
            formatVersatile: "versàtil",
            formatCompact: "compacte",
            formatNumeric: "numèric",
            stripText: "Una eina senzilla per a feina ben feta.",
            privacy: "El text es processa en aquest servidor i no es desa ni s'envia a serveis externs.",
            language: "Idioma",
            ca: "Català",
            en: "English"
        },
        en: {
            metaDescription: "Generate, decode and export Code 11, Code 39 and Code 93 barcodes.",
            title: "Barcode Studio — create barcodes",
            brandAria: "Barcode Studio, home",
            privateNote: "Private · No account",
            eyebrow: "CLEAR CODES. EASY WORK.",
            heading: "It starts with a line.",
            intro: "Create barcodes, check their content and export them in seconds.",
            workspaceAria: "Barcode tool",
            stepWorkspace: "YOUR WORKSPACE",
            whatToDo: "What do you want to do?",
            encode: "Create code",
            decode: "Read code",
            format: "FORMAT",
            code39: "versatile",
            code93: "compact",
            code11: "numeric",
            format39Hint: "Ideal for labels, inventory and general use.",
            format93Hint: "More compact, with internal data checking.",
            format11Hint: "Designed for numeric identifiers and hyphens.",
            inputText: "YOUR TEXT",
            patternText: "BARCODE PATTERN",
            placeholderText: "Write something interesting...",
            placeholderPattern: "Paste the pattern: bars █ and spaces",
            inputHintAscii: "ASCII up to 127 characters. Lowercase is supported.",
            inputHintCode11: "For a complete code, include start and end asterisks: *12345*.",
            inputHintDecode: "Paste the sequence of bars and spaces generated for this format.",
            submitEncode: "Generate my code",
            submitDecode: "Decode pattern",
            previewStep: "PREVIEW",
            previewGood: "Looks good.",
            previewDecode: "What does it say?",
            live: "LIVE",
            emptyEncodeTitle: "Your code will appear here",
            emptyEncodeHint: "Enter text and press “Generate my code”",
            emptyDecodeTitle: "Decoded text will appear here",
            emptyDecodeHint: "Paste a barcode pattern and press “Decode pattern”",
            encodedContent: "ENCODED CONTENT",
            decodedContent: "DECODED TEXT",
            copyPattern: "Copy pattern",
            copyText: "Copy text",
            copied: "Copied!",
            emptyValue: "(empty text)",
            requestFailed: "Request failed.",
            connectionFailed: "Could not connect to the application.",
            clipboardFailed: "Could not access the clipboard.",
            downloadSvg: "Download SVG",
            print: "Print",
            vector: "Vector and scalable",
            printReady: "Print ready",
            formatsStrip: "CHOOSE YOUR FORMAT",
            formatVersatile: "versatile",
            formatCompact: "compact",
            formatNumeric: "numeric",
            stripText: "A simple tool for work well done.",
            privacy: "Text is processed on this server and is not saved or sent to external services.",
            language: "Language",
            ca: "Català",
            en: "English"
        }
    };

    const stored = localStorage.getItem("barcodes-language");
    let language = stored === "en" ? "en" : "ca";

    function t(key) {
        return (translations[language] && translations[language][key]) || translations.en[key] || key;
    }

    function apply(root) {
        (root || document).querySelectorAll("[data-i18n]").forEach((element) => {
            element.textContent = t(element.dataset.i18n);
        });
        (root || document).querySelectorAll("[data-i18n-placeholder]").forEach((element) => {
            element.placeholder = t(element.dataset.i18nPlaceholder);
        });
        (root || document).querySelectorAll("[data-i18n-format]").forEach((element) => {
            const format = element.dataset.i18nFormat;
            const key = format === "39" ? "formatVersatile" : format === "93" ? "formatCompact" : "formatNumeric";
            element.textContent = `${format === "39" ? "Code 39" : format === "93" ? "Code 93" : "Code 11"} · ${t(key)}`;
        });
        (root || document).querySelectorAll("[data-i18n-aria]").forEach((element) => {
            element.setAttribute("aria-label", t(element.dataset.i18nAria));
        });
        document.documentElement.lang = language;
        document.title = t("title");
        const description = document.querySelector('meta[name="description"]');
        if (description) description.setAttribute("content", t("metaDescription"));
    }

    function setLanguage(next) {
        language = next === "en" ? "en" : "ca";
        localStorage.setItem("barcodes-language", language);
        apply();
        document.dispatchEvent(new CustomEvent("languagechange", { detail: { language } }));
    }

    window.i18n = { t, apply, setLanguage, getLanguage: () => language };
    document.addEventListener("DOMContentLoaded", () => apply());
    apply();
})();
