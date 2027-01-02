/**
 * notes_module.js — 记事编辑与工具模块（v13.57）
 * 从 mi_calendar_lite.html 拆分出来，便于后续维护与模块扩展。
 */
(function (global) {
  'use strict';

  var modalEl = null;
  var currentSaveHandler = null;

  function normalizeText(item) {
    if (typeof item === 'string') return item;
    if (item && typeof item === 'object') return String(item.text || item.title || '');
    return '';
  }

  function ensureModal() {
    if (modalEl) return modalEl;
    modalEl = document.createElement('div');
    modalEl.id = 'noteEditModal';
    modalEl.setAttribute('aria-hidden', 'true');
    modalEl.style.cssText = [
      'position:fixed',
      'inset:0',
      'z-index:1200',
      'display:none',
      'align-items:center',
      'justify-content:center',
      'padding:20px',
      'background:rgba(0,0,0,0.45)',
      'backdrop-filter:blur(2px)'
    ].join(';');

    modalEl.innerHTML =
      '<div role="dialog" aria-modal="true" style="' +
      'width:100%;max-width:420px;border-radius:16px;padding:16px;' +
      'background:var(--card,#ffffff);color:var(--text,#111827);' +
      'box-shadow:0 16px 40px rgba(0,0,0,0.24);">' +
      '  <div style="display:flex;align-items:center;justify-content:space-between;margin-bottom:10px;">' +
      '    <span style="font-size:15px;font-weight:700;">修改记事</span>' +
      '    <span id="noteEditDateLabel" style="font-size:12px;color:var(--primary,#dc2626);font-weight:600;"></span>' +
      '  </div>' +
      '  <textarea id="noteEditInput" rows="4" class="fortune-select" ' +
      '    style="width:100%;box-sizing:border-box;text-align:left;resize:vertical;padding:10px 12px;line-height:1.5;font-size:14px;" ' +
      '    placeholder="请输入记事内容..."></textarea>' +
      '  <div style="display:flex;justify-content:flex-end;gap:10px;margin-top:12px;">' +
      '    <button type="button" id="noteEditCancelBtn" class="fortune-btn" style="padding:7px 14px;font-size:13px;">取消</button>' +
      '    <button type="button" id="noteEditSaveBtn" class="fortune-btn primary" ' +
      '      style="padding:7px 16px;font-size:13px;background:var(--primary,#dc2626);color:#fff;border-color:var(--primary,#dc2626);">保存</button>' +
      '  </div>' +
      '</div>';

    document.body.appendChild(modalEl);

    function closeModal() {
      modalEl.style.display = 'none';
      modalEl.setAttribute('aria-hidden', 'true');
      currentSaveHandler = null;
    }

    var cancelBtn = modalEl.querySelector('#noteEditCancelBtn');
    var saveBtn = modalEl.querySelector('#noteEditSaveBtn');
    var inputEl = modalEl.querySelector('#noteEditInput');

    if (cancelBtn) cancelBtn.addEventListener('click', closeModal);
    modalEl.addEventListener('click', function (e) {
      if (e.target === modalEl) closeModal();
    });
    if (saveBtn) {
      saveBtn.addEventListener('click', function () {
        if (typeof currentSaveHandler !== 'function') return;
        var val = (inputEl ? inputEl.value : '').trim();
        var ok = currentSaveHandler(val);
        if (ok !== false) closeModal();
      });
    }
    if (inputEl) {
      inputEl.addEventListener('keydown', function (e) {
        if (e.key === 'Escape') {
          e.preventDefault();
          closeModal();
        } else if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') {
          e.preventDefault();
          if (saveBtn) saveBtn.click();
        }
      });
    }

    modalEl._close = closeModal;
    return modalEl;
  }

  function openEditModal(opts) {
    if (!opts) return;
    var el = ensureModal();
    var dateLabel = el.querySelector('#noteEditDateLabel');
    var inputEl = el.querySelector('#noteEditInput');
    if (dateLabel) dateLabel.textContent = opts.dKey || '';
    if (inputEl) inputEl.value = typeof opts.text === 'string' ? opts.text : '';
    currentSaveHandler = function (newText) {
      if (!newText) {
        if (typeof opts.onEmpty === 'function') opts.onEmpty();
        return false;
      }
      if (typeof opts.onSave === 'function') {
        return opts.onSave(newText);
      }
      return true;
    };
    el.style.display = 'flex';
    el.setAttribute('aria-hidden', 'false');
    if (inputEl) {
      setTimeout(function () {
        inputEl.focus();
        try {
          var len = inputEl.value.length;
          inputEl.setSelectionRange(len, len);
        } catch (_) {}
      }, 30);
    }
  }

  function updateNote(opts) {
    if (!opts || !opts.notesObj || !opts.dKey) return false;
    var arr = opts.notesObj[opts.dKey];
    var idx = Number(opts.idx);
    if (!Array.isArray(arr) || idx < 0 || idx >= arr.length) return false;
    var trimmed = String(opts.newText || '').trim();
    if (!trimmed) return false;

    var prev = arr[idx];
    if (prev && typeof prev === 'object') {
      arr[idx] = Object.assign({}, prev, { text: trimmed });
    } else {
      arr[idx] = trimmed;
    }

    if (opts.notesKey) {
      try {
        localStorage.setItem(opts.notesKey, JSON.stringify(opts.notesObj));
      } catch (_) {}
    }

    if (typeof opts.onAfterSave === 'function') {
      opts.onAfterSave(trimmed, opts.dKey, idx);
    }
    return true;
  }

  global.NotesModule = {
    normalizeText: normalizeText,
    openEditModal: openEditModal,
    updateNote: updateNote
  };
})(window);
