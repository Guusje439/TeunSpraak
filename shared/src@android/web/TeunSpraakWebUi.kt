/*
 * TeunSpraak - Open-source Nederlandse spraakcomputer (AAC) voor Android tablets.
 * Copyright (C) 2026 TeunSpraak Contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.guusje.teun_spraak.web

object TeunSpraakWebUi {
    fun buildHtml(): String = HTML_CONTENT

    private val HTML_CONTENT = """
<!DOCTYPE html>
<html lang="nl">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>TeunSpraak — Web Beheer</title>
<style>
  :root {
    --primary: #1565C0;
    --primary-dark: #0D47A1;
    --secondary: #2E7D32;
    --accent: #EF6C00;
    --danger: #C62828;
    --bg: #F1F5F9;
    --surface: #FFFFFF;
    --border: #CBD5E1;
    --text: #141B24;
    --muted: #475569;
    --radius: 16px;
  }
  * { box-sizing: border-box; }
  body {
    margin: 0;
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
    background: var(--bg);
    color: var(--text);
  }
  header {
    background: linear-gradient(135deg, #1565C0, #1E88E5);
    color: #fff;
    padding: 14px 22px;
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    box-shadow: 0 3px 12px rgba(21,101,192,0.22);
    position: sticky;
    top: 0;
    z-index: 20;
  }
  .brand {
    display: flex;
    align-items: center;
    gap: 12px;
  }
  .brand-logo {
    width: 42px; height: 42px; border-radius: 12px;
    background: #fff; color: var(--primary);
    display: flex; align-items: center; justify-content: center;
    font-size: 24px; box-shadow: 0 2px 6px rgba(0,0,0,0.15);
  }
  .brand h1 { margin: 0; font-size: 20px; line-height: 1.2; }
  .brand small { opacity: 0.9; font-size: 12px; }
  .header-actions {
    display: flex; flex-wrap: wrap; gap: 8px; align-items: center;
  }
  .badge {
    background: rgba(255,255,255,0.2);
    padding: 5px 11px; border-radius: 999px;
    font-size: 12px; font-weight: 600;
    display: inline-flex; align-items: center; gap: 6px;
  }
  .dot {
    width: 9px; height: 9px; border-radius: 50%; background: #69F0AE;
    display: inline-block;
  }
  button, .btn {
    border: none; cursor: pointer; font-family: inherit;
    font-size: 14px; font-weight: 600; border-radius: 11px;
    padding: 9px 14px; transition: transform 0.1s, opacity 0.15s, background 0.15s;
    display: inline-flex; align-items: center; gap: 6px;
  }
  button:active { transform: scale(0.97); }
  button:disabled { opacity: 0.5; cursor: not-allowed; }
  .btn-primary { background: var(--primary); color: #fff; }
  .btn-primary:hover { background: var(--primary-dark); }
  .btn-green { background: var(--secondary); color: #fff; }
  .btn-orange { background: var(--accent); color: #fff; }
  .btn-danger { background: var(--danger); color: #fff; }
  .btn-light { background: rgba(255,255,255,0.18); color: #fff; }
  .btn-light:hover { background: rgba(255,255,255,0.28); }
  .btn-outline {
    background: #fff; color: var(--text); border: 1.5px solid var(--border);
  }
  .btn-outline:hover { background: #F8FAFC; }
  .btn-sm { padding: 6px 10px; font-size: 13px; border-radius: 9px; }

  .layout {
    max-width: 1380px;
    margin: 18px auto;
    padding: 0 16px 32px;
    display: grid;
    grid-template-columns: 260px 1fr;
    gap: 18px;
  }
  @media (max-width: 920px) {
    .layout { grid-template-columns: 1fr; }
  }

  .card {
    background: var(--surface);
    border: 1px solid var(--border);
    border-radius: var(--radius);
    padding: 16px;
    box-shadow: 0 2px 8px rgba(15,23,42,0.04);
  }
  .sidebar h2 { margin: 0 0 10px; font-size: 16px; }
  .board-list { display: flex; flex-direction: column; gap: 7px; }
  .board-item {
    padding: 10px 12px; border-radius: 12px;
    border: 1.5px solid transparent;
    background: #F8FAFC; cursor: pointer;
    display: flex; justify-content: space-between; align-items: center;
    text-align: left;
  }
  .board-item.active {
    background: #E3F2FD; border-color: var(--primary); color: var(--primary-dark);
  }
  .board-item small { color: var(--muted); font-weight: 500; display: block; font-size: 12px; }

  .board-toolbar {
    display: flex; flex-wrap: wrap; gap: 12px; align-items: flex-end;
    justify-content: space-between; margin-bottom: 14px;
  }
  .field { display: flex; flex-direction: column; gap: 4px; }
  .field label { font-size: 12px; font-weight: 700; color: var(--muted); }
  input[type="text"], input[type="number"], input[type="password"], select, textarea {
    padding: 9px 11px; border: 1.5px solid var(--border); border-radius: 10px;
    font-family: inherit; font-size: 14px; background: #fff; color: var(--text);
  }
  input:focus, select:focus { outline: 2px solid #90CAF9; border-color: var(--primary); }

  .presets-row {
    display: flex; flex-wrap: wrap; gap: 6px; align-items: center; margin-bottom: 12px;
  }
  .hint-banner {
    background: #FFF3E0; border: 1.5px solid #FB8C00; color: #6D3200;
    padding: 10px 14px; border-radius: 12px; font-size: 13px; font-weight: 600;
    margin-bottom: 12px; display: flex; justify-content: space-between; align-items: center; gap: 10px;
  }

  .grid-stage {
    border-radius: 18px;
    padding: 14px;
    border: 2px solid var(--border);
    min-height: 440px;
  }
  .picto-grid {
    display: grid;
    gap: 10px;
  }
  .tile-slot {
    aspect-ratio: 1.18 / 1;
    min-height: 106px;
    border-radius: 16px;
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: space-between;
    padding: 8px;
    cursor: pointer;
    user-select: none;
    transition: transform 0.12s, box-shadow 0.12s;
  }
  .tile-slot.filled {
    border: 2.5px solid rgba(0,0,0,0.2);
    box-shadow: 0 3px 8px rgba(0,0,0,0.08);
  }
  .tile-slot.filled:hover { transform: translateY(-2px); box-shadow: 0 6px 14px rgba(0,0,0,0.12); }
  .tile-slot.empty {
    border: 2px dashed #94A3B8;
    background: rgba(255,255,255,0.65);
    color: var(--muted);
    justify-content: center;
    gap: 4px;
  }
  .tile-slot.empty:hover { background: #E3F2FD; border-color: var(--primary); color: var(--primary); }
  .tile-slot.move-selected { outline: 4px solid var(--accent); transform: scale(0.96); }
  .tile-slot.drag-over { outline: 3px dashed var(--primary); background: #E3F2FD !important; }
  .tile-slot.folder::before {
    content: "";
    position: absolute; top: -8px; left: 10px;
    width: 46px; height: 9px;
    background: inherit;
    border: 2px solid rgba(0,0,0,0.2); border-bottom: none;
    border-radius: 7px 7px 0 0;
  }
  .tile-visual {
    flex: 1; display: flex; align-items: center; justify-content: center;
    width: 100%; overflow: hidden;
  }
  .tile-visual img {
    max-width: 100%; max-height: 76px; object-fit: contain; border-radius: 8px;
  }
  .tile-emoji { font-size: 40px; line-height: 1; }
  .tile-label {
    font-weight: 700; font-size: 14px; text-align: center;
    width: 100%; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
    color: #141B24;
  }
  .tile-badges {
    position: absolute; top: 5px; right: 5px;
    display: flex; gap: 4px;
  }
  .tile-mini-btn {
    width: 26px; height: 26px; border-radius: 50%; padding: 0;
    justify-content: center; font-size: 13px;
    background: rgba(255,255,255,0.88); color: #141B24;
    border: 1px solid rgba(0,0,0,0.15);
  }
  .tile-mini-btn:hover { background: #fff; transform: scale(1.08); }

  /* Modals */
  .modal-backdrop {
    position: fixed; inset: 0; background: rgba(15,23,42,0.55);
    display: none; align-items: center; justify-content: center;
    padding: 16px; z-index: 100;
  }
  .modal-backdrop.open { display: flex; }
  .modal {
    background: #fff; border-radius: 22px; width: 100%; max-width: 860px;
    max-height: 92vh; display: flex; flex-direction: column;
    overflow: hidden; box-shadow: 0 20px 50px rgba(0,0,0,0.28);
  }
  .modal-header {
    padding: 16px 22px; border-bottom: 1px solid var(--border);
    display: flex; justify-content: space-between; align-items: center;
  }
  .modal-header h3 { margin: 0; font-size: 19px; }
  .modal-body {
    padding: 18px 22px; overflow-y: auto; display: flex; flex-direction: column; gap: 16px;
  }
  .modal-footer {
    padding: 14px 22px; border-top: 1px solid var(--border);
    display: flex; justify-content: space-between; align-items: center; gap: 10px;
    background: #F8FAFC;
  }
  .two-col { display: grid; grid-template-columns: 150px 1fr; gap: 16px; }
  @media (max-width: 650px) { .two-col { grid-template-columns: 1fr; } }

  .preview-tile {
    width: 140px; height: 140px; border-radius: 18px;
    border: 3px solid rgba(0,0,0,0.2);
    display: flex; flex-direction: column; align-items: center; justify-content: space-between;
    padding: 10px; margin: 0 auto;
  }
  .preview-tile img { max-width: 92px; max-height: 82px; object-fit: contain; border-radius: 8px; }
  .preview-tile .emoji { font-size: 56px; }

  .swatch-grid { display: flex; flex-wrap: wrap; gap: 8px; }
  .swatch {
    padding: 7px 11px; border-radius: 10px; border: 2px solid rgba(0,0,0,0.15);
    cursor: pointer; font-size: 12px; font-weight: 700; color: #141B24;
  }
  .swatch.selected { border-color: var(--primary); box-shadow: 0 0 0 2px #90CAF9; }
  .swatch small { display: block; font-weight: 500; font-size: 11px; color: #334155; }

  .tabs { display: flex; flex-wrap: wrap; gap: 6px; }
  .tab-btn {
    background: #F1F5F9; color: var(--text); border: 1.5px solid transparent;
    padding: 7px 12px; border-radius: 10px; font-size: 13px;
  }
  .tab-btn.active { background: #E3F2FD; border-color: var(--primary); color: var(--primary-dark); }

  .catalog-grid {
    display: grid; grid-template-columns: repeat(auto-fill, minmax(84px, 1fr));
    gap: 7px; max-height: 210px; overflow-y: auto;
    background: #F8FAFC; padding: 10px; border-radius: 12px; border: 1px solid var(--border);
  }
  .cat-item {
    background: #fff; border: 1.5px solid transparent; border-radius: 10px;
    padding: 7px 4px; text-align: center; cursor: pointer;
  }
  .cat-item.selected { border-color: var(--primary); background: #E3F2FD; }
  .cat-item .em { font-size: 28px; display: block; }
  .cat-item .lb { font-size: 11px; font-weight: 600; display: block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

  .sound-panel {
    background: #F8FAFC; border: 1px solid var(--border); border-radius: 14px;
    padding: 14px; display: flex; flex-direction: column; gap: 10px;
  }
  .row { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }
  .toggle-row {
    display: flex; justify-content: space-between; align-items: center; gap: 12px;
    padding: 8px 0; border-bottom: 1px solid #E2E8F0;
  }
  .toggle-row small { display: block; color: var(--muted); }
  .draw-wrap { display: flex; flex-direction: column; align-items: center; gap: 10px; }
  #drawCanvas {
    border: 2px solid var(--border); border-radius: 16px; background: #fff;
    touch-action: none; cursor: crosshair; max-width: 100%;
  }
  .toast {
    position: fixed; bottom: 20px; left: 50%; transform: translateX(-50%);
    background: #1E293B; color: #fff; padding: 11px 22px; border-radius: 999px;
    font-weight: 600; font-size: 14px; box-shadow: 0 6px 20px rgba(0,0,0,0.25);
    z-index: 200; opacity: 0; pointer-events: none; transition: opacity 0.2s;
  }
  .toast.show { opacity: 1; }
  .bg-dot {
    width: 30px; height: 30px; border-radius: 50%; border: 2px solid #94A3B8; cursor: pointer;
  }
  .bg-dot.selected { border-color: var(--primary); box-shadow: 0 0 0 2px #90CAF9; }
</style>
</head>
<body>

<header>
  <div class="brand">
    <div class="brand-logo">🗣️</div>
    <div>
      <h1>TeunSpraak — Web Beheer</h1>
      <small id="serverSubtitle">Verbinding maken met tablet...</small>
    </div>
  </div>
  <div class="header-actions">
    <span class="badge"><span class="dot"></span> Live gekoppeld met tablet</span>
    <button class="btn-light" onclick="openNewBoardModal()">➕ Nieuw bord</button>
    <button class="btn-light" onclick="openSettingsModal()">⚙️ Stem &amp; Instellingen</button>
    <button class="btn-light" onclick="downloadBackup()">💾 Back-up</button>
  </div>
</header>

<div class="layout">
  <aside class="card sidebar">
    <h2>📁 Borden (Categorieën)</h2>
    <div id="boardList" class="board-list"></div>
    <hr style="border:none;border-top:1px solid #E2E8F0;margin:14px 0;">
    <button class="btn-primary" style="width:100%;justify-content:center;" onclick="openNewBoardModal()">➕ Nieuw bord maken</button>
    <div style="margin-top:14px;font-size:12px;color:var(--muted);line-height:1.5;">
      <strong>Tip:</strong> Alle wijzigingen die je hier opslaat verschijnen <strong>direct live</strong> op het scherm van de tablet van Teun!
    </div>
  </aside>

  <main class="card">
    <div class="board-toolbar">
      <div class="field" style="flex:1;min-width:190px;">
        <label>Naam van dit bord</label>
        <input id="boardTitleInput" type="text" onchange="updateCurrentBoardMeta()" />
      </div>
      <div class="field" style="width:92px;">
        <label>Rijen (1–6)</label>
        <input id="boardRowsInput" type="number" min="1" max="6" onchange="updateCurrentBoardMeta()" />
      </div>
      <div class="field" style="width:104px;">
        <label>Kolommen (1–8)</label>
        <input id="boardColsInput" type="number" min="1" max="8" onchange="updateCurrentBoardMeta()" />
      </div>
      <div class="row">
        <button id="moveModeBtn" class="btn-outline" onclick="toggleMoveMode()">⇄ Verplaatsen</button>
        <button id="deleteBoardBtn" class="btn-outline" style="color:var(--danger);" onclick="deleteCurrentBoard()">🗑️ Verwijder bord</button>
      </div>
    </div>

    <div class="presets-row">
      <span style="font-size:12px;font-weight:700;color:var(--muted);">Snelle indeling:</span>
      <button class="btn-outline btn-sm" onclick="applyGridPreset(2,3)">2 × 3</button>
      <button class="btn-outline btn-sm" onclick="applyGridPreset(3,4)">3 × 4</button>
      <button class="btn-outline btn-sm" onclick="applyGridPreset(3,5)">3 × 5</button>
      <button class="btn-outline btn-sm" onclick="applyGridPreset(4,5)">4 × 5</button>
      <button class="btn-outline btn-sm" onclick="applyGridPreset(4,6)">4 × 6</button>
      <span style="margin-left:auto;font-size:12px;font-weight:700;color:var(--muted);">Achtergrond:</span>
      <div id="boardBgSwatches" class="row" style="gap:6px;"></div>
    </div>

    <div id="moveBanner" class="hint-banner" style="display:none;">
      <span id="moveBannerText">Verplaatsen actief: klik op een pictogram en daarna op de nieuwe plek (of sleep pictogrammen direct!).</span>
      <button class="btn-orange btn-sm" onclick="toggleMoveMode()">Klaar met verplaatsen</button>
    </div>

    <div id="gridStage" class="grid-stage">
      <div id="pictoGrid" class="picto-grid"></div>
    </div>
  </main>
</div>

<!-- MODAL: PICTOGRAM BEWERKEN -->
<div id="tileModal" class="modal-backdrop">
  <div class="modal">
    <div class="modal-header">
      <h3 id="tileModalTitle">Pictogram bewerken</h3>
      <button class="btn-outline btn-sm" onclick="closeTileModal()">✕ Sluiten</button>
    </div>
    <div class="modal-body">
      <div class="two-col">
        <div>
          <div id="tilePreview" class="preview-tile">
            <div class="tile-visual"><span class="emoji">💬</span></div>
            <div class="tile-label">Voorbeeld</div>
          </div>
          <div style="text-align:center;margin-top:8px;">
            <button class="btn-green btn-sm" onclick="testEditingTileOnTablet()">🔊 Test op tablet</button>
          </div>
        </div>
        <div style="display:flex;flex-direction:column;gap:10px;">
          <div class="tabs">
            <button id="typeSpeakBtn" class="tab-btn active" onclick="setEditingType('SPEAK')">🗣️ Spreekknop</button>
            <button id="typeFolderBtn" class="tab-btn" onclick="setEditingType('FOLDER')">📁 Map (opent bord)</button>
          </div>
          <div class="field">
            <label>Tekst op knop (bijv. Water, Mama)</label>
            <input id="tileLabelInput" type="text" oninput="onTileLabelInput()" />
          </div>
          <div class="field">
            <label>Nederlandse zin die wordt uitgesproken</label>
            <input id="tileSpokenInput" type="text" />
          </div>
          <div id="folderTargetBox" class="field" style="display:none;">
            <label>Welk bord opent deze map?</label>
            <select id="tileTargetBoardSelect"></select>
          </div>
        </div>
      </div>

      <div>
        <div style="font-weight:700;margin-bottom:8px;">🎨 Kleur van knop (AAC kleurensysteem)</div>
        <div id="colorSwatches" class="swatch-grid"></div>
      </div>

      <div>
        <div style="font-weight:700;margin-bottom:8px;">🖼️ Pictogram kiezen, foto uploaden of zelf tekenen</div>
        <div class="tabs" style="margin-bottom:10px;">
          <button id="visTabSymbol" class="tab-btn active" onclick="switchVisualTab('symbol')">😀 Symbolen</button>
          <button id="visTabPhoto" class="tab-btn" onclick="switchVisualTab('photo')">📷 Foto uploaden</button>
          <button id="visTabDraw" class="tab-btn" onclick="switchVisualTab('draw')">✏️ Zelf tekenen</button>
        </div>

        <div id="visPanelSymbol">
          <div class="row" style="margin-bottom:8px;">
            <input id="catalogSearch" type="text" placeholder="Zoek pictogram (bijv. appel, blij, hond, spelen)..." style="flex:1;" oninput="renderCatalog()" />
            <select id="catalogCategory" onchange="renderCatalog()"></select>
          </div>
          <div id="catalogGrid" class="catalog-grid"></div>
        </div>

        <div id="visPanelPhoto" style="display:none;" class="sound-panel">
          <div>Upload een eigen foto vanaf je computer of telefoon (PNG/JPG/WebP). Deze wordt direct op de tablet opgeslagen.</div>
          <input id="photoFileInput" type="file" accept="image/*" onchange="uploadTileImage(this)" />
          <div id="photoUploadStatus" style="font-size:13px;color:var(--primary);font-weight:600;"></div>
        </div>

        <div id="visPanelDraw" style="display:none;" class="sound-panel">
          <div class="draw-wrap">
            <div class="row" id="drawColors"></div>
            <div class="row">
              <label style="font-size:13px;font-weight:600;">Dikte:</label>
              <button class="btn-outline btn-sm" onclick="setDrawSize(5)">Dun</button>
              <button class="btn-outline btn-sm" onclick="setDrawSize(11)">Normaal</button>
              <button class="btn-outline btn-sm" onclick="setDrawSize(20)">Dik</button>
              <button class="btn-outline btn-sm" onclick="undoDraw()">↩️ Terug</button>
              <button class="btn-outline btn-sm" onclick="clearDraw()">🧹 Wissen</button>
              <button class="btn-primary btn-sm" onclick="saveDrawingToTablet()">✅ Tekening opslaan</button>
            </div>
            <canvas id="drawCanvas" width="320" height="320"></canvas>
          </div>
        </div>
      </div>

      <div>
        <div style="font-weight:700;margin-bottom:8px;">🔊 Geluid &amp; Nederlandse stem</div>
        <div class="tabs" style="margin-bottom:10px;">
          <button class="tab-btn" data-audio="DUTCH_TTS" onclick="setAudioMode('DUTCH_TTS')">🇳🇱 NL-stem (live)</button>
          <button class="tab-btn" data-audio="GENERATED_TTS_FILE" onclick="setAudioMode('GENERATED_TTS_FILE')">💾 NL-stem als geluid</button>
          <button class="tab-btn" data-audio="IMPORTED_AUDIO" onclick="setAudioMode('IMPORTED_AUDIO')">🎵 Eigen geluidsbestand</button>
          <button class="tab-btn" data-audio="RECORDED_AUDIO" onclick="setAudioMode('RECORDED_AUDIO')">🎙️ Opname</button>
          <button class="tab-btn" data-audio="BUILT_IN_EFFECT" onclick="setAudioMode('BUILT_IN_EFFECT')">🔔 Geluidseffect</button>
        </div>

        <div id="audioPanel" class="sound-panel"></div>
      </div>
    </div>
    <div class="modal-footer">
      <button id="deleteTileBtn" class="btn-danger" onclick="deleteEditingTile()">🗑️ Verwijderen</button>
      <div class="row">
        <button class="btn-outline" onclick="closeTileModal()">Annuleren</button>
        <button class="btn-primary" onclick="saveEditingTile()">💾 Opslaan naar tablet</button>
      </div>
    </div>
  </div>
</div>

<!-- MODAL: NIEUW BORD -->
<div id="newBoardModal" class="modal-backdrop">
  <div class="modal" style="max-width:460px;">
    <div class="modal-header">
      <h3>Nieuw bord aanmaken</h3>
      <button class="btn-outline btn-sm" onclick="closeNewBoardModal()">✕</button>
    </div>
    <div class="modal-body">
      <div class="field">
        <label>Naam van het bord (bijv. School, Dieren, Favorieten)</label>
        <input id="newBoardName" type="text" placeholder="Nieuw bord..." />
      </div>
      <div class="row">
        <div class="field" style="flex:1;">
          <label>Rijen</label>
          <input id="newBoardRows" type="number" min="1" max="6" value="3" />
        </div>
        <div class="field" style="flex:1;">
          <label>Kolommen</label>
          <input id="newBoardCols" type="number" min="1" max="8" value="4" />
        </div>
      </div>
    </div>
    <div class="modal-footer">
      <span></span>
      <div class="row">
        <button class="btn-outline" onclick="closeNewBoardModal()">Annuleren</button>
        <button class="btn-primary" onclick="confirmCreateBoard()">➕ Aanmaken</button>
      </div>
    </div>
  </div>
</div>

<!-- MODAL: STEM & INSTELLINGEN -->
<div id="settingsModal" class="modal-backdrop">
  <div class="modal" style="max-width:740px;">
    <div class="modal-header">
      <h3>⚙️ Nederlandse stem &amp; App-instellingen</h3>
      <button class="btn-outline btn-sm" onclick="closeSettingsModal()">✕ Sluiten</button>
    </div>
    <div class="modal-body" id="settingsBody"></div>
    <div class="modal-footer">
      <div class="row">
        <label class="btn btn-outline btn-sm" style="margin:0;">
          📂 JSON importeren
          <input type="file" accept=".json,application/json" style="display:none;" onchange="importBackupFile(this)" />
        </label>
        <button class="btn-outline btn-sm" style="color:var(--danger);" onclick="resetDefaults()">↺ Standaardborden</button>
      </div>
      <div class="row">
        <button class="btn-outline" onclick="closeSettingsModal()">Annuleren</button>
        <button class="btn-primary" onclick="saveSettingsFromModal()">💾 Opslaan naar tablet</button>
      </div>
    </div>
  </div>
</div>

<!-- MODAL: PINCODE -->
<div id="pinModal" class="modal-backdrop">
  <div class="modal" style="max-width:380px;">
    <div class="modal-header"><h3>🔒 Pincode vereist</h3></div>
    <div class="modal-body">
      <div>Voer de pincode van TeunSpraak in om de spraakcomputer via het netwerk te mogen aanpassen.</div>
      <input id="pinInput" type="password" inputmode="numeric" placeholder="Pincode (bijv. 1234)" onkeydown="if(event.key==='Enter')submitPin()" />
      <div id="pinError" style="color:var(--danger);font-size:13px;font-weight:600;"></div>
    </div>
    <div class="modal-footer">
      <span></span>
      <button class="btn-primary" onclick="submitPin()">Ontgrendelen</button>
    </div>
  </div>
</div>

<div id="toast" class="toast"></div>

<script>
let appState = null;
let serverInfo = {};
let speechInfo = {};
let presets = { aacColors: [], soundEffects: [] };
let catalog = [];
let currentBoardId = null;
let moveMode = false;
let selectedMovePos = null;
let authPin = sessionStorage.getItem('teunspraak_pin') || '';

const BOARD_BGS = ['#F4F7FB','#FFF9F2','#F2FBFD','#F8F3FC','#FFF5F5','#FFFFFF'];

// Tile editor state
let editingTile = null;
let editingPos = null;
let editingIsNew = true;

// Drawing canvas state
let drawStrokes = [];
let currentStroke = null;
let drawColor = '#141B24';
let drawSize = 11;
let isDrawing = false;

function showToast(msg) {
  const el = document.getElementById('toast');
  el.textContent = msg;
  el.classList.add('show');
  clearTimeout(window._toastTimer);
  window._toastTimer = setTimeout(() => el.classList.remove('show'), 2800);
}

function apiHeaders(extra = {}) {
  const h = Object.assign({}, extra);
  if (authPin) h['X-TeunSpraak-Pin'] = authPin;
  return h;
}

async function fetchState() {
  try {
    const res = await fetch('/api/state', { headers: apiHeaders(), cache: 'no-store' });
    const json = await res.json();
    if (json.authRequired && !json.authenticated) {
      document.getElementById('pinModal').classList.add('open');
      return;
    }
    document.getElementById('pinModal').classList.remove('open');
    appState = json.data;
    speechInfo = json.speechState || {};
    presets = json.presets || presets;
    catalog = json.catalog || [];
    serverInfo = json.serverInfo || {};

    const hostLabel = serverInfo.mdnsUrl || location.origin;
    document.getElementById('serverSubtitle').textContent =
      'Tablet: ' + hostLabel + ' • Kind: ' + (appState.settings.childName || 'Teun');

    if (!currentBoardId || !appState.boards.some(b => b.id === currentBoardId)) {
      currentBoardId = appState.homeBoardId || (appState.boards[0] && appState.boards[0].id);
    }
    renderAll();
  } catch (e) {
    showToast('Kan tablet niet bereiken: ' + e.message);
  }
}

async function submitPin() {
  authPin = document.getElementById('pinInput').value.trim();
  const res = await fetch('/api/auth/check', {
    method: 'POST',
    headers: apiHeaders({ 'Content-Type': 'application/json' }),
    body: JSON.stringify({ pin: authPin })
  });
  const j = await res.json();
  if (j.ok) {
    sessionStorage.setItem('teunspraak_pin', authPin);
    document.getElementById('pinError').textContent = '';
    await fetchState();
  } else {
    document.getElementById('pinError').textContent = 'Onjuiste pincode. Probeer opnieuw.';
  }
}

async function persistData(message = 'Opgeslagen op tablet!') {
  const res = await fetch('/api/data', {
    method: 'POST',
    headers: apiHeaders({ 'Content-Type': 'application/json' }),
    body: JSON.stringify(appState)
  });
  if (res.status === 401) {
    document.getElementById('pinModal').classList.add('open');
    return false;
  }
  if (!res.ok) {
    showToast('Opslaan mislukt');
    return false;
  }
  renderAll();
  if (message) showToast(message);
  return true;
}

function getCurrentBoard() {
  return appState.boards.find(b => b.id === currentBoardId) || appState.boards[0];
}

function renderAll() {
  if (!appState) return;
  renderBoardList();
  renderCurrentBoard();
}

function renderBoardList() {
  const list = document.getElementById('boardList');
  list.innerHTML = '';
  appState.boards.forEach(b => {
    const btn = document.createElement('button');
    btn.className = 'board-item' + (b.id === currentBoardId ? ' active' : '');
    const isHome = b.id === appState.homeBoardId;
    btn.innerHTML = '<div><strong>' + escapeHtml(b.title) + (isHome ? ' 🏠' : '') + '</strong>' +
      '<small>' + b.rows + '×' + b.columns + ' • ' + b.tiles.length + ' pictogrammen</small></div>';
    btn.onclick = () => {
      currentBoardId = b.id;
      selectedMovePos = null;
      renderAll();
    };
    list.appendChild(btn);
  });
}

function renderCurrentBoard() {
  const board = getCurrentBoard();
  if (!board) return;

  document.getElementById('boardTitleInput').value = board.title;
  document.getElementById('boardRowsInput').value = board.rows;
  document.getElementById('boardColsInput').value = board.columns;
  document.getElementById('deleteBoardBtn').disabled = (board.id === appState.homeBoardId);

  const bgWrap = document.getElementById('boardBgSwatches');
  bgWrap.innerHTML = '';
  BOARD_BGS.forEach(hex => {
    const dot = document.createElement('div');
    dot.className = 'bg-dot' + ((board.backgroundColorHex || '').toLowerCase() === hex.toLowerCase() ? ' selected' : '');
    dot.style.background = hex;
    dot.onclick = () => {
      board.backgroundColorHex = hex;
      persistData('Achtergrondkleur aangepast');
    };
    bgWrap.appendChild(dot);
  });

  const stage = document.getElementById('gridStage');
  stage.style.background = board.backgroundColorHex || '#F4F7FB';

  const moveBtn = document.getElementById('moveModeBtn');
  moveBtn.className = moveMode ? 'btn-orange' : 'btn-outline';
  moveBtn.textContent = moveMode ? '⇄ Verplaatsen: AAN' : '⇄ Verplaatsen';
  document.getElementById('moveBanner').style.display = moveMode ? 'flex' : 'none';
  if (moveMode) {
    document.getElementById('moveBannerText').textContent = selectedMovePos
      ? 'Klik nu op de nieuwe plek om het pictogram te verplaatsen of te ruilen.'
      : 'Verplaatsen actief: klik op een pictogram om het te verplaatsen (of sleep direct).';
  }

  const grid = document.getElementById('pictoGrid');
  grid.style.gridTemplateColumns = 'repeat(' + board.columns + ', minmax(0, 1fr))';
  grid.innerHTML = '';

  const lookup = {};
  board.tiles.forEach(t => { lookup[t.row + '_' + t.col] = t; });

  for (let r = 0; r < board.rows; r++) {
    for (let c = 0; c < board.columns; c++) {
      const tile = lookup[r + '_' + c];
      const slot = document.createElement('div');
      const isSelected = moveMode && selectedMovePos && selectedMovePos.row === r && selectedMovePos.col === c;
      slot.className = 'tile-slot ' + (tile ? 'filled' : 'empty') +
        (tile && tile.type === 'FOLDER' ? ' folder' : '') +
        (isSelected ? ' move-selected' : '');

      // Drag & drop support
      slot.ondragover = (e) => { e.preventDefault(); slot.classList.add('drag-over'); };
      slot.ondragleave = () => slot.classList.remove('drag-over');
      slot.ondrop = (e) => {
        e.preventDefault();
        slot.classList.remove('drag-over');
        try {
          const from = JSON.parse(e.dataTransfer.getData('text/plain'));
          if (from.row !== r || from.col !== c) {
            swapPositions(board, from.row, from.col, r, c);
          }
        } catch (_) {}
      };

      if (tile) {
        slot.style.background = tile.colorHex || '#FFFFFF';
        slot.draggable = true;
        slot.ondragstart = (e) => {
          e.dataTransfer.setData('text/plain', JSON.stringify({ row: r, col: c }));
        };

        const visualHtml = (tile.visual && tile.visual.kind === 'IMAGE_FILE' && tile.visual.imageFileName)
          ? '<img src="/api/media/image/' + encodeURIComponent(tile.visual.imageFileName) + '" alt="" />'
          : '<span class="tile-emoji">' + escapeHtml((tile.visual && tile.visual.symbol) || '💬') + '</span>';

        const modeIcon = tile.type === 'FOLDER' ? '📁'
          : (tile.audio && tile.audio.mode === 'RECORDED_AUDIO' ? '🎙️'
          : (tile.audio && tile.audio.mode === 'BUILT_IN_EFFECT' ? '🔔'
          : (tile.audio && tile.audio.mode !== 'DUTCH_TTS' ? '🎵' : '')));

        slot.innerHTML =
          '<div class="tile-badges">' +
            (modeIcon ? '<span class="tile-mini-btn" style="pointer-events:none;">' + modeIcon + '</span>' : '') +
            '<button class="tile-mini-btn" title="Test geluid op tablet" onclick="event.stopPropagation();speakTileOnTablet(\'' + board.id + '\',\'' + tile.id + '\')">🔊</button>' +
          '</div>' +
          '<div class="tile-visual">' + visualHtml + '</div>' +
          '<div class="tile-label">' + escapeHtml(tile.label) + '</div>';

        slot.onclick = () => {
          if (moveMode) {
            handleMoveClick(board, r, c);
          } else {
            openTileModal(r, c, tile);
          }
        };
      } else {
        slot.innerHTML = '<div style="font-size:26px;">➕</div><div style="font-size:12px;font-weight:600;">' +
          (moveMode && selectedMovePos ? 'Hier plaatsen' : 'Toevoegen') + '</div>';
        slot.onclick = () => {
          if (moveMode && selectedMovePos) {
            handleMoveClick(board, r, c);
          } else if (!moveMode) {
            openTileModal(r, c, null);
          }
        };
      }
      grid.appendChild(slot);
    }
  }
}

function toggleMoveMode() {
  moveMode = !moveMode;
  selectedMovePos = null;
  renderCurrentBoard();
}

function handleMoveClick(board, row, col) {
  if (!selectedMovePos) {
    selectedMovePos = { row, col };
    renderCurrentBoard();
    return;
  }
  if (selectedMovePos.row === row && selectedMovePos.col === col) {
    selectedMovePos = null;
    renderCurrentBoard();
    return;
  }
  swapPositions(board, selectedMovePos.row, selectedMovePos.col, row, col);
  selectedMovePos = null;
}

function swapPositions(board, r1, c1, r2, c2) {
  const t1 = board.tiles.find(t => t.row === r1 && t.col === c1);
  const t2 = board.tiles.find(t => t.row === r2 && t.col === c2);
  if (t1) { t1.row = r2; t1.col = c2; }
  if (t2) { t2.row = r1; t2.col = c1; }
  persistData('Pictogram verplaatst!');
}

function updateCurrentBoardMeta() {
  const board = getCurrentBoard();
  board.title = document.getElementById('boardTitleInput').value.trim() || board.title;
  board.rows = Math.max(1, Math.min(6, parseInt(document.getElementById('boardRowsInput').value) || board.rows));
  board.columns = Math.max(1, Math.min(8, parseInt(document.getElementById('boardColsInput').value) || board.columns));
  persistData('Indeling aangepast naar ' + board.rows + ' × ' + board.columns);
}

function applyGridPreset(r, c) {
  const board = getCurrentBoard();
  board.rows = r;
  board.columns = c;
  persistData('Indeling gewijzigd naar ' + r + ' × ' + c);
}

function openNewBoardModal() {
  document.getElementById('newBoardName').value = '';
  document.getElementById('newBoardModal').classList.add('open');
}
function closeNewBoardModal() {
  document.getElementById('newBoardModal').classList.remove('open');
}
function confirmCreateBoard() {
  const name = document.getElementById('newBoardName').value.trim();
  if (!name) return;
  const rows = Math.max(1, Math.min(6, parseInt(document.getElementById('newBoardRows').value) || 3));
  const cols = Math.max(1, Math.min(8, parseInt(document.getElementById('newBoardCols').value) || 4));
  const id = 'board_' + Math.random().toString(36).slice(2, 10);
  appState.boards.push({ id, title: name, rows, columns: cols, backgroundColorHex: '#F4F7FB', tiles: [] });
  currentBoardId = id;
  closeNewBoardModal();
  persistData('Bord "' + name + '" aangemaakt!');
}

function deleteCurrentBoard() {
  const board = getCurrentBoard();
  if (board.id === appState.homeBoardId) return;
  if (!confirm('Weet je zeker dat je bord "' + board.title + '" wilt verwijderen?')) return;
  appState.boards = appState.boards.filter(b => b.id !== board.id);
  appState.boards.forEach(b => b.tiles.forEach(t => { if (t.targetBoardId === board.id) t.targetBoardId = null; }));
  currentBoardId = appState.homeBoardId;
  persistData('Bord verwijderd');
}

async function speakTileOnTablet(boardId, tileId) {
  await fetch('/api/speak', {
    method: 'POST',
    headers: apiHeaders({ 'Content-Type': 'application/json' }),
    body: JSON.stringify({ boardId, tileId })
  });
}

async function speakTextOnTablet(text, speechRate, pitch) {
  await fetch('/api/speak', {
    method: 'POST',
    headers: apiHeaders({ 'Content-Type': 'application/json' }),
    body: JSON.stringify({ text, speechRate, pitch })
  });
}

// --- TILE EDITOR ---

function openTileModal(row, col, tile) {
  editingPos = { row, col };
  editingIsNew = !tile;
  editingTile = tile ? JSON.parse(JSON.stringify(tile)) : {
    id: 'tile_' + Math.random().toString(36).slice(2, 10),
    row, col,
    label: '',
    spokenText: '',
    type: 'SPEAK',
    targetBoardId: null,
    visual: { kind: 'SYMBOL', symbol: '💬', imageFileName: null },
    audio: { mode: 'DUTCH_TTS', audioFileName: null, effectId: 'bell', customSpeechRate: null, customPitch: null },
    colorHex: '#FFF59D'
  };

  document.getElementById('tileModalTitle').textContent = editingIsNew ? 'Nieuw pictogram maken' : 'Pictogram bewerken';
  document.getElementById('deleteTileBtn').style.display = editingIsNew ? 'none' : 'inline-flex';
  document.getElementById('tileLabelInput').value = editingTile.label;
  document.getElementById('tileSpokenInput').value = editingTile.spokenText;
  document.getElementById('photoUploadStatus').textContent = '';

  const select = document.getElementById('tileTargetBoardSelect');
  select.innerHTML = '';
  appState.boards.filter(b => b.id !== currentBoardId).forEach(b => {
    const opt = document.createElement('option');
    opt.value = b.id; opt.textContent = b.title;
    select.appendChild(opt);
  });
  if (editingTile.targetBoardId) select.value = editingTile.targetBoardId;

  // Populate catalog categories
  const catSel = document.getElementById('catalogCategory');
  const cats = ['Alles', ...new Set(catalog.map(e => e.category))];
  catSel.innerHTML = cats.map(c => '<option value="' + escapeHtml(c) + '">' + escapeHtml(c) + '</option>').join('');
  document.getElementById('catalogSearch').value = '';

  setEditingType(editingTile.type);
  renderColorSwatches();
  renderCatalog();
  switchVisualTab('symbol');
  setAudioMode(editingTile.audio.mode || 'DUTCH_TTS');
  updateTilePreview();
  initDrawingPad();

  document.getElementById('tileModal').classList.add('open');
}

function closeTileModal() {
  document.getElementById('tileModal').classList.remove('open');
}

function onTileLabelInput() {
  const newLabel = document.getElementById('tileLabelInput').value;
  const spokenEl = document.getElementById('tileSpokenInput');
  if (spokenEl.value === editingTile.label || !spokenEl.value) {
    spokenEl.value = newLabel;
  }
  editingTile.label = newLabel;
  editingTile.spokenText = spokenEl.value;
  updateTilePreview();
}

function setEditingType(type) {
  editingTile.type = type;
  document.getElementById('typeSpeakBtn').classList.toggle('active', type === 'SPEAK');
  document.getElementById('typeFolderBtn').classList.toggle('active', type === 'FOLDER');
  document.getElementById('folderTargetBox').style.display = (type === 'FOLDER') ? 'flex' : 'none';
}

function renderColorSwatches() {
  const wrap = document.getElementById('colorSwatches');
  wrap.innerHTML = '';
  presets.aacColors.forEach(c => {
    const d = document.createElement('div');
    d.className = 'swatch' + ((editingTile.colorHex || '').toLowerCase() === c.hex.toLowerCase() ? ' selected' : '');
    d.style.background = c.hex;
    d.innerHTML = escapeHtml(c.name) + '<small>' + escapeHtml(c.categoryHint) + '</small>';
    d.onclick = () => {
      editingTile.colorHex = c.hex;
      renderColorSwatches();
      updateTilePreview();
    };
    wrap.appendChild(d);
  });
}

function switchVisualTab(tab) {
  ['symbol', 'photo', 'draw'].forEach(t => {
    document.getElementById('visTab' + t[0].toUpperCase() + t.slice(1)).classList.toggle('active', t === tab);
    document.getElementById('visPanel' + t[0].toUpperCase() + t.slice(1)).style.display = (t === tab) ? 'block' : 'none';
  });
}

function renderCatalog() {
  const q = document.getElementById('catalogSearch').value.trim().toLowerCase();
  const cat = document.getElementById('catalogCategory').value || 'Alles';
  const grid = document.getElementById('catalogGrid');
  grid.innerHTML = '';
  catalog.filter(e =>
    (cat === 'Alles' || e.category === cat) &&
    (!q || e.label.toLowerCase().includes(q) || (e.keywords || '').toLowerCase().includes(q))
  ).forEach(entry => {
    const div = document.createElement('div');
    const selected = editingTile.visual.kind === 'SYMBOL' && editingTile.visual.symbol === entry.symbol;
    div.className = 'cat-item' + (selected ? ' selected' : '');
    div.innerHTML = '<span class="em">' + entry.symbol + '</span><span class="lb">' + escapeHtml(entry.label) + '</span>';
    div.onclick = () => {
      editingTile.visual.kind = 'SYMBOL';
      editingTile.visual.symbol = entry.symbol;
      if (!document.getElementById('tileLabelInput').value.trim()) {
        document.getElementById('tileLabelInput').value = entry.label;
        document.getElementById('tileSpokenInput').value = entry.label;
        editingTile.label = entry.label;
        editingTile.spokenText = entry.label;
      }
      renderCatalog();
      updateTilePreview();
    };
    grid.appendChild(div);
  });
}

function updateTilePreview() {
  const box = document.getElementById('tilePreview');
  box.style.background = editingTile.colorHex || '#FFFFFF';
  const visHtml = (editingTile.visual.kind === 'IMAGE_FILE' && editingTile.visual.imageFileName)
    ? '<img src="/api/media/image/' + encodeURIComponent(editingTile.visual.imageFileName) + '" />'
    : '<span class="emoji">' + escapeHtml(editingTile.visual.symbol || '💬') + '</span>';
  box.innerHTML = '<div class="tile-visual">' + visHtml + '</div><div class="tile-label">' +
    escapeHtml(document.getElementById('tileLabelInput').value || 'Voorbeeld') + '</div>';
}

async function uploadTileImage(input) {
  const file = input.files && input.files[0];
  if (!file) return;
  const status = document.getElementById('photoUploadStatus');
  status.textContent = 'Foto uploaden naar tablet...';
  const buf = await file.arrayBuffer();
  const res = await fetch('/api/media/image', {
    method: 'POST',
    headers: apiHeaders({ 'Content-Type': 'application/octet-stream' }),
    body: buf
  });
  const json = await res.json();
  if (json.fileName) {
    editingTile.visual.kind = 'IMAGE_FILE';
    editingTile.visual.imageFileName = json.fileName;
    status.textContent = 'Foto opgeslagen op tablet!';
    updateTilePreview();
  } else {
    status.textContent = 'Uploaden mislukt: ' + (json.error || '');
  }
}

// --- DRAWING PAD ---
const DRAW_PALETTE = ['#141B24','#D32F2F','#F57C00','#FBC02D','#388E3C','#0097A7','#1976D2','#7B1FA2','#E91E63','#795548','#FFFFFF'];

function initDrawingPad() {
  const paletteWrap = document.getElementById('drawColors');
  paletteWrap.innerHTML = '';
  DRAW_PALETTE.forEach((col, i) => {
    const b = document.createElement('div');
    b.className = 'bg-dot' + (drawColor === col ? ' selected' : '');
    b.style.background = col;
    b.title = (i === DRAW_PALETTE.length - 1) ? 'Gum' : col;
    b.onclick = () => { drawColor = col; initDrawingPad(); };
    paletteWrap.appendChild(b);
  });

  const canvas = document.getElementById('drawCanvas');
  if (!canvas._bound) {
    canvas._bound = true;
    const getPos = (e) => {
      const rect = canvas.getBoundingClientRect();
      const pt = e.touches ? e.touches[0] : e;
      return {
        x: (pt.clientX - rect.left) * (canvas.width / rect.width),
        y: (pt.clientY - rect.top) * (canvas.height / rect.height)
      };
    };
    const start = (e) => {
      e.preventDefault();
      isDrawing = true;
      currentStroke = { color: drawColor, size: drawSize, pts: [getPos(e)] };
      redrawCanvas();
    };
    const move = (e) => {
      if (!isDrawing || !currentStroke) return;
      e.preventDefault();
      currentStroke.pts.push(getPos(e));
      redrawCanvas();
    };
    const end = () => {
      if (isDrawing && currentStroke) {
        drawStrokes.push(currentStroke);
        currentStroke = null;
      }
      isDrawing = false;
      redrawCanvas();
    };
    canvas.addEventListener('pointerdown', start);
    canvas.addEventListener('pointermove', move);
    window.addEventListener('pointerup', end);
  }
  drawStrokes = [];
  redrawCanvas();
}

function setDrawSize(s) { drawSize = s; }
function undoDraw() { drawStrokes.pop(); redrawCanvas(); }
function clearDraw() { drawStrokes = []; redrawCanvas(); }

function redrawCanvas() {
  const canvas = document.getElementById('drawCanvas');
  const ctx = canvas.getContext('2d');
  ctx.fillStyle = '#FFFFFF';
  ctx.fillRect(0, 0, canvas.width, canvas.height);
  const all = currentStroke ? [...drawStrokes, currentStroke] : drawStrokes;
  all.forEach(st => {
    if (!st.pts.length) return;
    ctx.strokeStyle = st.color;
    ctx.fillStyle = st.color;
    ctx.lineWidth = st.size;
    ctx.lineCap = 'round';
    ctx.lineJoin = 'round';
    if (st.pts.length === 1) {
      ctx.beginPath();
      ctx.arc(st.pts[0].x, st.pts[0].y, st.size / 2, 0, Math.PI * 2);
      ctx.fill();
    } else {
      ctx.beginPath();
      ctx.moveTo(st.pts[0].x, st.pts[0].y);
      for (let i = 1; i < st.pts.length; i++) ctx.lineTo(st.pts[i].x, st.pts[i].y);
      ctx.stroke();
    }
  });
}

async function saveDrawingToTablet() {
  const canvas = document.getElementById('drawCanvas');
  const blob = await new Promise(resolve => canvas.toBlob(resolve, 'image/png'));
  const buf = await blob.arrayBuffer();
  const res = await fetch('/api/media/image', {
    method: 'POST',
    headers: apiHeaders({ 'Content-Type': 'application/octet-stream' }),
    body: buf
  });
  const json = await res.json();
  if (json.fileName) {
    editingTile.visual.kind = 'IMAGE_FILE';
    editingTile.visual.imageFileName = json.fileName;
    updateTilePreview();
    showToast('Tekening opgeslagen als pictogram!');
  }
}

// --- AUDIO STUDIO ---

function setAudioMode(mode) {
  editingTile.audio.mode = mode;
  document.querySelectorAll('[data-audio]').forEach(btn => {
    btn.classList.toggle('active', btn.getAttribute('data-audio') === mode);
  });
  renderAudioPanel();
}

function renderAudioPanel() {
  const panel = document.getElementById('audioPanel');
  const mode = editingTile.audio.mode;
  const rate = editingTile.audio.customSpeechRate ?? appState.settings.speechRate;
  const pitch = editingTile.audio.customPitch ?? appState.settings.pitch;

  if (mode === 'DUTCH_TTS') {
    const hasCustom = editingTile.audio.customSpeechRate != null || editingTile.audio.customPitch != null;
    panel.innerHTML =
      '<div>De Nederlandse spraakengine op de tablet spreekt de tekst live uit.</div>' +
      '<div class="row">' +
        '<button class="btn-primary btn-sm" onclick="testEditingTileOnTablet()">🔊 Beluister op tablet</button>' +
        '<label style="font-size:13px;"><input type="checkbox" ' + (hasCustom ? 'checked' : '') + ' onchange="toggleCustomTts(this.checked)" /> Eigen snelheid / toonhoogte</label>' +
      '</div>' +
      (hasCustom ? (
        '<div class="row">' +
          '<label>Snelheid (' + Math.round(rate * 100) + '%): <input type="range" min="0.45" max="1.8" step="0.05" value="' + rate + '" oninput="editingTile.audio.customSpeechRate=parseFloat(this.value);renderAudioPanel()" /></label>' +
          '<label>Toonhoogte (' + Math.round(pitch * 100) + '%): <input type="range" min="0.6" max="1.8" step="0.05" value="' + pitch + '" oninput="editingTile.audio.customPitch=parseFloat(this.value);renderAudioPanel()" /></label>' +
        '</div>'
      ) : '');
  } else if (mode === 'GENERATED_TTS_FILE') {
    panel.innerHTML =
      '<div>Laat de <strong>Nederlandse stem op de tablet</strong> een vast geluidsbestand (.wav) genereren vanuit de tekst.</div>' +
      '<div class="row">' +
        '<label>Snelheid (' + Math.round(rate * 100) + '%): <input type="range" min="0.45" max="1.8" step="0.05" value="' + rate + '" oninput="editingTile.audio.customSpeechRate=parseFloat(this.value);renderAudioPanel()" /></label>' +
        '<label>Toonhoogte (' + Math.round(pitch * 100) + '%): <input type="range" min="0.6" max="1.8" step="0.05" value="' + pitch + '" oninput="editingTile.audio.customPitch=parseFloat(this.value);renderAudioPanel()" /></label>' +
      '</div>' +
      '<div class="row">' +
        '<button class="btn-primary btn-sm" onclick="generateDutchWavOnTablet()">🇳🇱 Genereer Nederlands geluid (.wav)</button>' +
        (editingTile.audio.audioFileName ? '<audio controls src="/api/media/audio/' + encodeURIComponent(editingTile.audio.audioFileName) + '"></audio>' : '') +
      '</div>' +
      '<div id="ttsGenStatus" style="font-size:13px;color:var(--primary);font-weight:600;">' +
        (editingTile.audio.audioFileName ? 'Gekoppeld bestand: ' + escapeHtml(editingTile.audio.audioFileName) : '') +
      '</div>';
  } else if (mode === 'IMPORTED_AUDIO' || mode === 'RECORDED_AUDIO') {
    panel.innerHTML =
      '<div>Upload een eigen geluidsbestand (.mp3, .wav, .m4a, .ogg) vanaf je computer of telefoon — of neem direct een eigen stem op op de tablet zelf.</div>' +
      '<input type="file" accept="audio/*" onchange="uploadTileAudio(this)" />' +
      (editingTile.audio.audioFileName ? '<audio controls src="/api/media/audio/' + encodeURIComponent(editingTile.audio.audioFileName) + '"></audio>' : '') +
      '<div id="audioUploadStatus" style="font-size:13px;color:var(--primary);font-weight:600;">' +
        (editingTile.audio.audioFileName ? 'Huidig geluidsbestand: ' + escapeHtml(editingTile.audio.audioFileName) : 'Nog geen geluidsbestand gekozen') +
      '</div>';
  } else if (mode === 'BUILT_IN_EFFECT') {
    panel.innerHTML = '<div>Kies een ingebouwd offline geluidseffect:</div><div class="row">' +
      presets.soundEffects.map(fx =>
        '<button class="tab-btn ' + (editingTile.audio.effectId === fx.id ? 'active' : '') + '" onclick="selectEffect(\'' + fx.id + '\')">' +
        fx.emoji + ' ' + escapeHtml(fx.name) + '</button>'
      ).join('') + '</div>';
  }
}

function toggleCustomTts(enabled) {
  if (enabled) {
    editingTile.audio.customSpeechRate = appState.settings.speechRate;
    editingTile.audio.customPitch = appState.settings.pitch;
  } else {
    editingTile.audio.customSpeechRate = null;
    editingTile.audio.customPitch = null;
  }
  renderAudioPanel();
}

async function generateDutchWavOnTablet() {
  const txt = document.getElementById('tileSpokenInput').value.trim() || document.getElementById('tileLabelInput').value.trim();
  if (!txt) { showToast('Vul eerst Nederlandse tekst in'); return; }
  document.getElementById('ttsGenStatus').textContent = 'Nederlands geluid wordt gegenereerd op de tablet...';
  const res = await fetch('/api/tts/generate', {
    method: 'POST',
    headers: apiHeaders({ 'Content-Type': 'application/json' }),
    body: JSON.stringify({
      text: txt,
      speechRate: editingTile.audio.customSpeechRate ?? appState.settings.speechRate,
      pitch: editingTile.audio.customPitch ?? appState.settings.pitch
    })
  });
  const json = await res.json();
  if (json.fileName) {
    editingTile.audio.audioFileName = json.fileName;
    renderAudioPanel();
    showToast('Nederlands geluid gegenereerd!');
  } else {
    document.getElementById('ttsGenStatus').textContent = 'Mislukt: ' + (json.error || '');
  }
}

async function uploadTileAudio(input) {
  const file = input.files && input.files[0];
  if (!file) return;
  const ext = (file.name.split('.').pop() || 'm4a').toLowerCase();
  document.getElementById('audioUploadStatus').textContent = 'Geluid uploaden naar tablet...';
  const buf = await file.arrayBuffer();
  const res = await fetch('/api/media/audio', {
    method: 'POST',
    headers: apiHeaders({ 'Content-Type': 'application/octet-stream', 'X-File-Ext': ext }),
    body: buf
  });
  const json = await res.json();
  if (json.fileName) {
    editingTile.audio.audioFileName = json.fileName;
    renderAudioPanel();
    showToast('Geluidsbestand opgeslagen op tablet!');
  } else {
    document.getElementById('audioUploadStatus').textContent = 'Uploaden mislukt';
  }
}

function selectEffect(id) {
  editingTile.audio.effectId = id;
  renderAudioPanel();
  fetch('/api/speak', {
    method: 'POST',
    headers: apiHeaders({ 'Content-Type': 'application/json' }),
    body: JSON.stringify({ effectId: id })
  });
}

function testEditingTileOnTablet() {
  const txt = document.getElementById('tileSpokenInput').value.trim() || document.getElementById('tileLabelInput').value.trim() || 'Hallo Teun';
  if (editingTile.audio.mode === 'BUILT_IN_EFFECT') {
    selectEffect(editingTile.audio.effectId || 'bell');
  } else if (editingTile.audio.audioFileName && editingTile.audio.mode !== 'DUTCH_TTS') {
    fetch('/api/speak', {
      method: 'POST',
      headers: apiHeaders({ 'Content-Type': 'application/json' }),
      body: JSON.stringify({ audioFileName: editingTile.audio.audioFileName })
    });
  } else {
    speakTextOnTablet(
      txt,
      editingTile.audio.customSpeechRate ?? appState.settings.speechRate,
      editingTile.audio.customPitch ?? appState.settings.pitch
    );
  }
}

function saveEditingTile() {
  const board = getCurrentBoard();
  editingTile.label = document.getElementById('tileLabelInput').value.trim() || 'Knop';
  editingTile.spokenText = document.getElementById('tileSpokenInput').value.trim() || editingTile.label;
  editingTile.targetBoardId = editingTile.type === 'FOLDER' ? (document.getElementById('tileTargetBoardSelect').value || null) : null;
  editingTile.row = editingPos.row;
  editingTile.col = editingPos.col;

  board.tiles = board.tiles.filter(t => t.id !== editingTile.id && !(t.row === editingPos.row && t.col === editingPos.col));
  board.tiles.push(editingTile);
  closeTileModal();
  persistData('Pictogram "' + editingTile.label + '" opgeslagen!');
}

function deleteEditingTile() {
  const board = getCurrentBoard();
  board.tiles = board.tiles.filter(t => t.id !== editingTile.id);
  closeTileModal();
  persistData('Pictogram verwijderd');
}

// --- SETTINGS MODAL ---

function openSettingsModal() {
  const s = appState.settings;
  const voices = speechInfo.availableDutchVoices || [];
  const voiceOptions = '<option value="">Automatisch (Nederlands)</option>' +
    voices.map(v => '<option value="' + escapeHtml(v.id) + '" ' + (s.voiceName === v.id ? 'selected' : '') + '>' + escapeHtml(v.displayName) + '</option>').join('');

  document.getElementById('settingsBody').innerHTML =
    '<div class="sound-panel">' +
      '<strong>🇳🇱 Nederlandse spraakstem op tablet</strong>' +
      '<div style="font-size:13px;color:var(--muted);">' + escapeHtml(speechInfo.statusMessage || '') + '</div>' +
      '<div class="field"><label>Kies stem</label><select id="setVoice">' + voiceOptions + '</select></div>' +
      '<div class="row">' +
        '<div class="field" style="flex:1;"><label>Spreeksnelheid (<span id="rateLbl">' + Math.round(s.speechRate*100) + '</span>%)</label>' +
        '<input id="setRate" type="range" min="0.45" max="1.65" step="0.05" value="' + s.speechRate + '" oninput="document.getElementById(\'rateLbl\').textContent=Math.round(this.value*100)" /></div>' +
        '<div class="field" style="flex:1;"><label>Toonhoogte (<span id="pitchLbl">' + Math.round(s.pitch*100) + '</span>%)</label>' +
        '<input id="setPitch" type="range" min="0.6" max="1.7" step="0.05" value="' + s.pitch + '" oninput="document.getElementById(\'pitchLbl\').textContent=Math.round(this.value*100)" /></div>' +
      '</div>' +
      '<div class="row">' +
        '<input id="testVoicePhrase" type="text" style="flex:1;" value="Hallo! Ik ben ' + escapeHtml(s.childName || 'Teun') + '. Dit is mijn spraakcomputer." />' +
        '<button class="btn-green btn-sm" onclick="testSettingsVoice()">🔊 Test op tablet</button>' +
      '</div>' +
    '</div>' +

    '<div class="field"><label>Naam van gebruiker</label><input id="setChildName" type="text" value="' + escapeHtml(s.childName || 'Teun') + '" /></div>' +

    '<div class="toggle-row"><div><strong>Zinsbalk bovenaan tonen</strong><small>Bouw hele zinnen met meerdere pictogrammen</small></div><input id="setSentenceBar" type="checkbox" ' + (s.showSentenceBar ? 'checked' : '') + ' /></div>' +
    '<div class="toggle-row"><div><strong>Direct uitspreken bij aanraken</strong><small>Spreek elk pictogram direct uit</small></div><input id="setSpeakOnTap" type="checkbox" ' + (s.speakOnTileTap ? 'checked' : '') + ' /></div>' +
    '<div class="toggle-row"><div><strong>Automatisch terug naar startbord</strong><small>Na het kiezen in een map terug naar start</small></div><input id="setAutoHome" type="checkbox" ' + (s.autoReturnToHome ? 'checked' : '') + ' /></div>' +
    '<div class="toggle-row"><div><strong>Hoog contrast modus</strong><small>Donkere achtergrond met extra hoog contrast</small></div><input id="setHighContrast" type="checkbox" ' + (s.highContrastMode ? 'checked' : '') + ' /></div>' +

    '<div class="row">' +
      '<div class="field" style="flex:1;"><label>Tekstpositie</label><select id="setLabelPos">' +
        '<option value="BOTTOM" ' + (s.labelPosition==='BOTTOM'?'selected':'') + '>Onder pictogram</option>' +
        '<option value="TOP" ' + (s.labelPosition==='TOP'?'selected':'') + '>Boven pictogram</option>' +
        '<option value="NONE" ' + (s.labelPosition==='NONE'?'selected':'') + '>Geen tekst</option>' +
      '</select></div>' +
      '<div class="field" style="flex:1;"><label>Kinderslot op tablet</label><select id="setLockMode">' +
        '<option value="LONG_PRESS" ' + (s.lockMode==='LONG_PRESS'?'selected':'') + '>2 sec. ingedrukt houden</option>' +
        '<option value="PIN" ' + (s.lockMode==='PIN'?'selected':'') + '>Pincode</option>' +
        '<option value="NONE" ' + (s.lockMode==='NONE'?'selected':'') + '>Geen slot</option>' +
      '</select></div>' +
      '<div class="field" style="width:130px;"><label>Pincode</label><input id="setPin" type="text" value="' + escapeHtml(s.pinCode || '1234') + '" /></div>' +
    '</div>' +

    '<div class="sound-panel">' +
      '<strong>🌐 Web-beheer via hostname van de tablet</strong>' +
      '<div class="row">' +
        '<div class="field" style="flex:1;"><label>Hostname (wordt http://&lt;naam&gt;.local:' + (s.webPort || 8080) + ')</label><input id="setWebHostname" type="text" value="' + escapeHtml(s.webHostname || 'teunspraak') + '" /></div>' +
        '<div class="field" style="width:100px;"><label>Poort</label><input id="setWebPort" type="number" min="1024" max="65535" value="' + (s.webPort || 8080) + '" /></div>' +
      '</div>' +
      '<label style="font-size:13px;"><input id="setWebPin" type="checkbox" ' + (s.webRequirePin ? 'checked' : '') + ' /> Pincode vragen bij openen van deze website</label>' +
    '</div>';

  document.getElementById('settingsModal').classList.add('open');
}

function closeSettingsModal() {
  document.getElementById('settingsModal').classList.remove('open');
}

function testSettingsVoice() {
  speakTextOnTablet(
    document.getElementById('testVoicePhrase').value,
    parseFloat(document.getElementById('setRate').value),
    parseFloat(document.getElementById('setPitch').value)
  );
}

async function saveSettingsFromModal() {
  const s = appState.settings;
  s.childName = document.getElementById('setChildName').value.trim() || 'Teun';
  s.voiceName = document.getElementById('setVoice').value || null;
  s.speechRate = parseFloat(document.getElementById('setRate').value) || 0.92;
  s.pitch = parseFloat(document.getElementById('setPitch').value) || 1.05;
  s.showSentenceBar = document.getElementById('setSentenceBar').checked;
  s.speakOnTileTap = document.getElementById('setSpeakOnTap').checked;
  s.autoReturnToHome = document.getElementById('setAutoHome').checked;
  s.highContrastMode = document.getElementById('setHighContrast').checked;
  s.labelPosition = document.getElementById('setLabelPos').value;
  s.lockMode = document.getElementById('setLockMode').value;
  s.pinCode = document.getElementById('setPin').value.replace(/\D/g, '').slice(0, 6) || '1234';
  s.webHostname = document.getElementById('setWebHostname').value.trim() || 'teunspraak';
  s.webPort = Math.max(1024, Math.min(65535, parseInt(document.getElementById('setWebPort').value) || 8080));
  s.webRequirePin = document.getElementById('setWebPin').checked;

  closeSettingsModal();
  await persistData('Instellingen opgeslagen op tablet!');
}

function downloadBackup() {
  const blob = new Blob([JSON.stringify(appState, null, 2)], { type: 'application/json' });
  const a = document.createElement('a');
  a.href = URL.createObjectURL(blob);
  a.download = 'TeunSpraak_backup.json';
  a.click();
  showToast('Back-up gedownload');
}

async function importBackupFile(input) {
  const file = input.files && input.files[0];
  if (!file) return;
  try {
    const text = await file.text();
    const parsed = JSON.parse(text);
    if (!parsed.boards || !parsed.boards.length) {
      showToast('Ongeldig back-upbestand');
      return;
    }
    appState = parsed;
    currentBoardId = appState.homeBoardId;
    closeSettingsModal();
    await persistData('Back-up hersteld op tablet!');
  } catch (e) {
    showToast('Fout bij lezen JSON: ' + e.message);
  }
}

async function resetDefaults() {
  if (!confirm('Alle standaard Nederlandse borden herstellen? Eigen wijzigingen worden overschreven.')) return;
  const res = await fetch('/api/reset', { method: 'POST', headers: apiHeaders() });
  if (res.ok) {
    closeSettingsModal();
    await fetchState();
    showToast('Standaardborden hersteld op tablet!');
  }
}

function escapeHtml(str) {
  return String(str || '').replace(/[&<>"']/g, m => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  })[m]);
}

fetchState();
</script>
</body>
</html>
    """.trimIndent()
}
