// Trash2Cash - the upload form and the results (runs in the browser)

const STORAGE_KEY = "trash2cash.items";
const MAX_ITEM_SLOTS = 3;
const MAX_PHOTO_BYTES = 4 * 1024 * 1024;   // 4 MB, same limit as the Java side
const SUGGESTED_MARKUP = 0.5;              // suggested price = cost + 50% (same rule as the Java ProfitCalculator)


// ---------- small helpers ----------

// Makes text safe to put inside HTML (use it on every text that came from a user or a server)
function escapeHtml(value) {
  const div = document.createElement("div");
  div.textContent = String(value ?? "");
  return div.innerHTML.replace(/"/g, "&quot;").replace(/'/g, "&#039;");
}

// Only lets real picture links through. Anything else becomes "" (no picture).
function safeImageSrc(src) {
  const text = String(src ?? "");
  const isPhotoData = /^data:image\/(jpeg|png|webp);base64,[A-Za-z0-9+/=]+$/.test(text);
  return isPhotoData ? text : "";
}

// Shrinks the photo to at most 800 pixels and turns it into a JPEG text (data URI)
function preparePhoto(file) {
  if (!file) return Promise.resolve("");

  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => {
      const image = new Image();
      image.onload = () => {
        const maxSize = 800;
        const scale = Math.min(1, maxSize / Math.max(image.naturalWidth, image.naturalHeight));
        const canvas = document.createElement("canvas");
        canvas.width = Math.max(1, Math.round(image.naturalWidth * scale));
        canvas.height = Math.max(1, Math.round(image.naturalHeight * scale));

        const context = canvas.getContext("2d");
        context.fillStyle = "#ffffff";                       // so see-through PNGs do not turn black
        context.fillRect(0, 0, canvas.width, canvas.height);
        context.drawImage(image, 0, 0, canvas.width, canvas.height);

        try {
          resolve(canvas.toDataURL("image/jpeg", 0.7));
        } catch (error) {
          reject(error);
        }
      };
      image.onerror = () => reject(new Error("The selected image could not be read."));
      image.src = reader.result;
    };
    reader.onerror = () => reject(reader.error || new Error("Failed to read file."));
    reader.readAsDataURL(file);
  });
}


// ---------- Upcyling recos displyes as text ----------


// ---------- the profit calculator ----------
// If the user leaves "Your price" empty, we suggest one: cost + 50%.
function calculateProfit(cost, made, price) {
  if (cost <= 0) {
    return "Enter the cost to make one first.";
  }
  const suggested = cost * (1 + SUGGESTED_MARKUP);
  const priceUsed = price > 0 ? price : suggested;
  const profit = (priceUsed - cost) * made;
  const word = profit >= 0 ? "Possible profit" : "Possible loss";
  return `Suggested price: ${suggested.toFixed(2)} each. Price used: ${priceUsed.toFixed(2)} each. ${word}: ${Math.abs(profit).toFixed(2)}.`;
}


// ---------- showing the results ----------
function renderWasteResults(items) {
  const layout = document.querySelector("#results-layout");
  const emptyBox = document.querySelector("#empty-results");
  if (!layout) return;

  if (!Array.isArray(items) || items.length === 0) {
    emptyBox?.classList.remove("hide");
    layout.classList.add("hide");
    layout.innerHTML = "";
    return;
  }

  emptyBox?.classList.add("hide");
  layout.classList.remove("hide");

  const radios = items.map((item, index) =>
    `<input type="radio" name="item" id="choose${index + 1}"${index === 0 ? " checked" : ""}>`
  ).join("");

  const tabs = items.map((item, index) => {
    const name = item.itemName || item.description || `Item ${item.rowNumber || index + 1}`;
    const typeLabel = item.analysisFailed
      ? "Not identified"
      : (item.materialCategory || (item.userMarkedRecyclable ? "Marked recyclable" : "Marked not recyclable"));
    const photoSrc = safeImageSrc(item.photoDataUri || item.photoData);

    return `
      <label class="item-tab" for="choose${index + 1}">
        <span class="thumb">${photoSrc ? `<img src="${escapeHtml(photoSrc)}" alt="${escapeHtml(name)}">` : ""}</span>
        <span class="item-tab-text">
          <span class="item-tab-name">${escapeHtml(name)}</span>
          <span class="item-tab-type">${escapeHtml(typeLabel)}</span>
        </span>
      </label>`;
  }).join("");

  const details = items.map((item, index) => {
    const name = item.itemName || item.description || `Item ${item.rowNumber || index + 1}`;
    const photoSrc = safeImageSrc(item.photoDataUri || item.photoData);
    const photoHtml = photoSrc
      ? `<img src="${escapeHtml(photoSrc)}" alt="${escapeHtml(name)}">`
      : `<span class="photo-label">No photo uploaded</span>`;
    const conditionText = (item.condition || "GOOD").toLowerCase();
    const qty = Math.max(1, Number(item.quantity) || 1);
    const weight = Math.max(0, Number(item.weightKg) || 0);

    if (item.analysisFailed) {
      return `
        <article class="item-detail" id="detail${index + 1}">
          <div class="photo-box">
            ${photoHtml}
            <div class="photo-caption">
              <strong>${escapeHtml(name)}</strong>
              <span class="badge">Not identified</span>
            </div>
          </div>
          <div class="column">
            <h3>We couldn't identify this item</h3>
            <p>${escapeHtml(item.errorMessage || "Choose a clearer photo or add more details, then try again.")}</p>
            <p><a class="button" href="#top">Back to the form</a></p>
          </div>
        </article>`;
    }

    const warningHtml = item.showRecyclableWarning
      ? `<div class="warning"><span class="warning-icon">!</span><p>${escapeHtml(item.warningMessage || "Recyclability selection may not match material guidance.")}</p></div>`
      : (!item.userMarkedRecyclable
        ? `<div class="warning"><span class="warning-icon">!</span><p>Double-check local recycling and disposal rules before discarding.</p></div>`
        : "");

    // every recommendation from the server (Sell, Donate, Recycle...), or the old single action
    let actionHtml;
    if (Array.isArray(item.recommendations) && item.recommendations.length > 0) {
      actionHtml = item.recommendations.map((rec) =>
        `<div class="action"><h3>${escapeHtml(rec.action)}</h3><p>${escapeHtml(rec.reason)}</p><p>${escapeHtml(rec.details)}</p></div>`
      ).join("");
    } else if (item.primaryAction) {
      actionHtml = `<div class="action"><h3>${escapeHtml(item.primaryAction)}</h3><p>${escapeHtml(item.recyclingSteps || item.disposalGuidance || "")}</p></div>`;
    } else {
      actionHtml = `<div class="action"><h3>Reuse or recycle</h3><p>${escapeHtml(item.diyUpcycleIdea || "Keep reusable parts and follow local recycling rules for this item.")}</p></div>`;
    }

    const hasValueRange = Number(item.estimatedMaxValue) > 0;
    const valueHtml = hasValueRange
      ? `<div class="value"><b>₱${escapeHtml(Number(item.estimatedMinValue || 0).toFixed(2))} – ₱${escapeHtml(Number(item.estimatedMaxValue).toFixed(2))}</b><span class="small-text">Estimated Philippine peso value${item.valueBasis ? ", " + escapeHtml(item.valueBasis) : ""}. Estimate only; actual prices vary by location, condition, and buyer.</span></div>`
      : "";

    // 0 means "no suggestion", so we leave the box empty
    const defaultCost = Number(item.suggestedMaterialCost) > 0 ? item.suggestedMaterialCost : "";
    const defaultPrice = Number(item.suggestedSellingPrice) > 0 ? item.suggestedSellingPrice : "";
    const sourceText = item.dataSourceNote || "Local waste authority guidance";

    // electronic or other items cannot be upcycled, so they get no calculator and no pictures
    const canUpcycle = item.canUpcycle !== false;
    const calcHtml = canUpcycle ? `
          <form class="calc">
            <h3>Profit calculator</h3>
            <div class="calc-fields">
              <label>Cost to make one<input type="number" name="cost" min="0" step="0.01" value="${escapeHtml(defaultCost)}"></label>
              <label>How many<input type="number" name="made" min="1" value="${qty}"></label>
              <label>Your price<input type="number" name="price" min="0" step="0.01" value="${escapeHtml(defaultPrice)}"></label>
            </div>
            <div class="calc-bottom">
              <button type="submit" class="button small">Calculate</button>
              <p class="calc-result">Enter the cost, then press Calculate.</p>
            </div>
          </form>` : "";

    return `
      <article class="item-detail${canUpcycle ? "" : " two-columns"}" id="detail${index + 1}">
        <div class="photo-box">
          ${photoHtml}
          <div class="photo-caption">
            <strong>${escapeHtml(name)}</strong>
            ${item.materialCategory ? `<span class="badge">${escapeHtml(item.materialCategory)}</span>` : ""}
            <span class="badge">${escapeHtml(conditionText)}</span>
            <span class="badge">${qty} item${qty === 1 ? "" : "s"}</span>
          </div>
        </div>

        <div class="column">
          ${warningHtml}
          ${valueHtml}
          ${actionHtml}
          <p class="small-text">Weight: ${weight} kg | Qty: ${qty} | Source: ${escapeHtml(sourceText)}</p>

          ${calcHtml}
        </div>

      </article>`;
  }).join("");

  layout.innerHTML = `
    ${radios}
    <aside class="white-box item-list">
      <h2>Your items</h2>
      ${tabs}
      <a class="button" href="#top">Add more items</a>
    </aside>
    <section class="white-box details-box">${details}</section>`;

  layout.querySelectorAll(".calc").forEach((calcForm) => {
    calcForm.addEventListener("submit", (event) => {
      event.preventDefault();
      const cost = Number(calcForm.elements.cost.value) || 0;
      const made = Math.max(1, Math.floor(Number(calcForm.elements.made.value) || 1));
      const price = Number(calcForm.elements.price.value) || 0;
      calcForm.querySelector(".calc-result").textContent = calculateProfit(cost, made, price);
    });
  });
}


// ---------- analyzing the items ----------
// The photo is kept as text (a data URI), so this turns it back into a file to send.
function dataUriToBlob(dataUri) {
  const parts = dataUri.split(",");
  const mime = parts[0].match(/data:(.*?);base64/)[1];
  const bytes = atob(parts[1]);
  const array = new Uint8Array(bytes.length);
  for (let i = 0; i < bytes.length; i += 1) {
    array[i] = bytes.charCodeAt(i);
  }
  return new Blob([array], { type: mime });
}

// Sends the items to the Java server (POST /api/analyze) and gets the results back.
// The photos go as real files (FormData), with the same field names as the form.
async function analyzeItems(items) {
  const formData = new FormData();
  items.forEach((item) => {
    const n = item.rowNumber;
    formData.append(`description${n}`, item.description);
    formData.append(`condition${n}`, item.condition);
    formData.append(`recyclable${n}`, item.userMarkedRecyclable ? "yes" : "no");
    formData.append(`weight${n}`, item.weightKg);
    formData.append(`quantity${n}`, item.quantity);
    if (item.photoDataUri) {
      formData.append(`photo${n}`, dataUriToBlob(item.photoDataUri), `photo${n}.jpg`);
    }
  });

  const response = await fetch("/api/analyze", { method: "POST", body: formData });

  // the session ended: go back to the login page
  if (response.status === 401) {
    alert("Your session ended. Please sign in again.");
    window.location.href = "login.html";
    throw new Error("");
  }

  let data = null;
  try {
    data = await response.json();
  } catch (error) {
    // the answer was not JSON
  }
  if (!response.ok || !Array.isArray(data)) {
    throw new Error((data && data.error) || "The server could not analyze the items.");
  }

  // the server does not send the photo back, so we add our own photo to each result
  return data.map((result) => {
    const mine = items.find((item) => item.rowNumber === result.rowNumber) || {};
    return { ...mine, ...result, photoDataUri: mine.photoDataUri || "", photoData: mine.photoData || "" };
  });
}


// ---------- the upload form ----------
function readWasteForm() {
  const form = document.querySelector("#waste-form");
  if (!form) return;

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const submitButton = form.querySelector("button[type=submit]");
    const items = [];

    for (let rowNumber = 1; rowNumber <= MAX_ITEM_SLOTS; rowNumber += 1) {
      const description = form.elements[`description${rowNumber}`]?.value.trim() || "";
      const file = form.elements[`photo${rowNumber}`]?.files?.[0];

      if (!description && !file) continue;

      if (file && !file.type.startsWith("image/")) {
        alert(`Item ${rowNumber}: please choose a picture (JPEG, PNG or WebP).`);
        return;
      }
      if (file && file.size > MAX_PHOTO_BYTES) {
        alert(`Item ${rowNumber}: the photo is bigger than 4 MB.`);
        return;
      }

      let photoData = "";
      try {
        photoData = await preparePhoto(file);
      } catch (error) {
        alert(error.message);
        return;
      }

      items.push({
        rowNumber,
        photoData,
        photoDataUri: photoData,
        mimeType: photoData ? "image/jpeg" : "",          // preparePhoto always makes a JPEG
        description,
        condition: form.elements[`condition${rowNumber}`]?.value || "GOOD",
        userMarkedRecyclable: form.elements[`recyclable${rowNumber}`]?.value === "yes",
        weightKg: Math.max(0, Number(form.elements[`weight${rowNumber}`]?.value) || 0),
        quantity: Math.max(1, Math.floor(Number(form.elements[`quantity${rowNumber}`]?.value) || 1))
      });
    }

    if (items.length === 0) {
      alert("Add a photo or description for at least one item.");
      return;
    }

    submitButton.disabled = true;                          // stops a double click
    submitButton.textContent = "Analyzing...";
    try {
      const results = await analyzeItems(items);
      try {
        sessionStorage.setItem(STORAGE_KEY, JSON.stringify(results));
      } catch (error) {
        console.warn("Could not save items to sessionStorage:", error);
      }
      renderWasteResults(results);
      document.querySelector("#results")?.scrollIntoView({ behavior: "smooth" });
    } catch (error) {
      if (error.message) {
        alert(error.message);
      }
    } finally {
      submitButton.disabled = false;
      submitButton.textContent = "Analyze my items";
    }
  });
}


// ---------- signing out ----------
// The results are kept in the browser tab, so we delete them when someone signs out.
// Otherwise the next person who signs in on the same tab would see them.
function clearResultsOnSignOut() {
  document.querySelectorAll('.top-links a[href="landing.html"], a[href="/logout"]').forEach((link) => {
    link.addEventListener("click", () => {
      try {
        sessionStorage.removeItem(STORAGE_KEY);
      } catch (error) {
        console.warn("Could not clear sessionStorage:", error);
      }
    });
  });
}


// ---------- start ----------
readWasteForm();
clearResultsOnSignOut();

let savedItems = [];
try {
  const saved = JSON.parse(sessionStorage.getItem(STORAGE_KEY) || "[]");
  savedItems = Array.isArray(saved) ? saved : [];
} catch (error) {
  console.warn("Could not read items from sessionStorage:", error);
}
renderWasteResults(savedItems);
