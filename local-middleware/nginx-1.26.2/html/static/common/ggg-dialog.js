/**
 * g商城 统一网页弹窗与轻提示组件 (替代原生 alert / confirm)
 * 提供全局函数：
 *   - gggToast(message, type, duration)       // type: 'success' | 'error' | 'warning' | 'info'
 *   - gggAlert(message, options)              // options: { title, type, okText, onOk }
 *   - gggConfirm(message, onOk, options)      // options: { title, type, okText, cancelText, onCancel }
 */
(function (window, document) {
  if (window.__gggDialogLoaded) return;
  window.__gggDialogLoaded = true;

  var STYLE_ID = 'ggg-dialog-style';
  function ensureStyle() {
    if (document.getElementById(STYLE_ID)) return;
    var css = [
      '.ggg-dlg-mask{position:fixed;inset:0;background:rgba(15,23,42,.48);backdrop-filter:blur(3px);-webkit-backdrop-filter:blur(3px);z-index:99998;display:flex;align-items:center;justify-content:center;padding:16px;opacity:0;transition:opacity .18s ease;}',
      '.ggg-dlg-mask.show{opacity:1;}',
      '.ggg-dlg-box{width:400px;max-width:100%;background:#fff;border-radius:14px;box-shadow:0 20px 56px rgba(15,23,42,.24);border:1px solid #eceef2;overflow:hidden;transform:scale(.94) translateY(8px);transition:transform .2s cubic-bezier(.16,1,.3,1);font-family:"PingFang SC","Microsoft YaHei",-apple-system,sans-serif;}',
      '.ggg-dlg-mask.show .ggg-dlg-box{transform:scale(1) translateY(0);}',
      '.ggg-dlg-head{display:flex;align-items:center;justify-content:space-between;padding:16px 20px 12px;border-bottom:1px solid #f2f3f6;}',
      '.ggg-dlg-title-wrap{display:flex;align-items:center;gap:10px;}',
      '.ggg-dlg-ico{width:26px;height:26px;border-radius:50%;display:inline-flex;align-items:center;justify-content:center;font-size:14px;font-weight:800;flex-shrink:0;}',
      '.ggg-dlg-ico.info{background:#eef4ff;color:#1677ff;}',
      '.ggg-dlg-ico.success{background:#f0fdf4;color:#16a34a;}',
      '.ggg-dlg-ico.warning{background:#fff7ed;color:#ea580c;}',
      '.ggg-dlg-ico.error,.ggg-dlg-ico.danger{background:#fff1f0;color:#e1251b;}',
      '.ggg-dlg-title{font-size:15.5px;font-weight:700;color:#1f2329;margin:0;}',
      '.ggg-dlg-close{background:none;border:none;font-size:18px;color:#999;cursor:pointer;width:28px;height:28px;border-radius:6px;line-height:26px;text-align:center;transition:all .15s;}',
      '.ggg-dlg-close:hover{background:#f4f5f7;color:#333;}',
      '.ggg-dlg-body{padding:18px 22px 22px;font-size:14px;line-height:1.68;color:#4b5563;word-break:break-word;}',
      '.ggg-dlg-foot{display:flex;justify-content:flex-end;gap:10px;padding:12px 20px 16px;background:#fafbfc;border-top:1px solid #f2f3f6;}',
      '.ggg-dlg-btn{padding:8px 20px;border-radius:8px;font-size:13.5px;font-weight:600;cursor:pointer;border:1px solid transparent;transition:all .15s;line-height:1.3;}',
      '.ggg-dlg-btn-cancel{background:#fff;color:#4b5563;border-color:#dcdfe6;}',
      '.ggg-dlg-btn-cancel:hover{border-color:#b8bec9;color:#1f2329;background:#f8f9fb;}',
      '.ggg-dlg-btn-ok{background:#e1251b;color:#fff;box-shadow:0 3px 10px rgba(225,37,27,.24);}',
      '.ggg-dlg-btn-ok:hover{background:#c81623;}',
      '.ggg-toast-wrap{position:fixed;top:24px;left:50%;transform:translateX(-50%);z-index:99999;display:flex;flex-direction:column;align-items:center;gap:10px;pointer-events:none;max-width:calc(100vw - 32px);}',
      '.ggg-toast{pointer-events:auto;display:inline-flex;align-items:center;gap:10px;padding:11px 18px;border-radius:10px;background:#1f2329;color:#fff;font-size:13.5px;font-weight:500;box-shadow:0 12px 32px rgba(15,23,42,.24);opacity:0;transform:translateY(-10px);transition:all .2s ease;font-family:"PingFang SC","Microsoft YaHei",-apple-system,sans-serif;}',
      '.ggg-toast.show{opacity:1;transform:translateY(0);}',
      '.ggg-toast-dot{width:18px;height:18px;border-radius:50%;display:inline-flex;align-items:center;justify-content:center;font-size:11px;font-weight:800;flex-shrink:0;}',
      '.ggg-toast.success .ggg-toast-dot{background:#16a34a;color:#fff;}',
      '.ggg-toast.error .ggg-toast-dot{background:#e1251b;color:#fff;}',
      '.ggg-toast.warning .ggg-toast-dot{background:#f59e0b;color:#fff;}',
      '.ggg-toast.info .ggg-toast-dot{background:#3b82f6;color:#fff;}'
    ].join('');
    var s = document.createElement('style');
    s.id = STYLE_ID;
    s.textContent = css;
    document.head.appendChild(s);
  }

  function iconFor(type) {
    if (type === 'success') return '✓';
    if (type === 'error' || type === 'danger') return '✕';
    if (type === 'warning') return '!';
    return 'i';
  }

  function gggToast(message, type, duration) {
    ensureStyle();
    type = type || 'info';
    duration = duration || 2600;
    var wrap = document.getElementById('gggToastWrap');
    if (!wrap) {
      wrap = document.createElement('div');
      wrap.id = 'gggToastWrap';
      wrap.className = 'ggg-toast-wrap';
      document.body.appendChild(wrap);
    }
    var el = document.createElement('div');
    el.className = 'ggg-toast ' + type;
    var dot = document.createElement('span');
    dot.className = 'ggg-toast-dot';
    dot.textContent = iconFor(type);
    var txt = document.createElement('span');
    txt.textContent = String(message == null ? '' : message);
    el.appendChild(dot);
    el.appendChild(txt);
    wrap.appendChild(el);
    setTimeout(function () { el.classList.add('show'); }, 15);
    setTimeout(function () {
      el.classList.remove('show');
      setTimeout(function () { if (el.parentNode) el.parentNode.removeChild(el); }, 220);
    }, duration);
  }

  function openModal(opts) {
    ensureStyle();
    opts = opts || {};
    var type = opts.type || 'info';
    var title = opts.title || (opts.isConfirm ? '确认操作' : '温馨提示');
    var okText = opts.okText || (opts.isConfirm ? '确定' : '知道了');
    var cancelText = opts.cancelText || '取消';

    var mask = document.createElement('div');
    mask.className = 'ggg-dlg-mask';

    var box = document.createElement('div');
    box.className = 'ggg-dlg-box';

    var head = document.createElement('div');
    head.className = 'ggg-dlg-head';
    var titleWrap = document.createElement('div');
    titleWrap.className = 'ggg-dlg-title-wrap';
    var ico = document.createElement('span');
    ico.className = 'ggg-dlg-ico ' + type;
    ico.textContent = iconFor(type);
    var h3 = document.createElement('h3');
    h3.className = 'ggg-dlg-title';
    h3.textContent = title;
    titleWrap.appendChild(ico);
    titleWrap.appendChild(h3);

    var closeBtn = document.createElement('button');
    closeBtn.type = 'button';
    closeBtn.className = 'ggg-dlg-close';
    closeBtn.innerHTML = '&times;';
    head.appendChild(titleWrap);
    head.appendChild(closeBtn);

    var body = document.createElement('div');
    body.className = 'ggg-dlg-body';
    body.textContent = String(opts.message == null ? '' : opts.message);

    var foot = document.createElement('div');
    foot.className = 'ggg-dlg-foot';

    var cancelBtn = null;
    if (opts.isConfirm) {
      cancelBtn = document.createElement('button');
      cancelBtn.type = 'button';
      cancelBtn.className = 'ggg-dlg-btn ggg-dlg-btn-cancel';
      cancelBtn.textContent = cancelText;
      foot.appendChild(cancelBtn);
    }

    var okBtn = document.createElement('button');
    okBtn.type = 'button';
    okBtn.className = 'ggg-dlg-btn ggg-dlg-btn-ok';
    okBtn.textContent = okText;
    foot.appendChild(okBtn);

    box.appendChild(head);
    box.appendChild(body);
    box.appendChild(foot);
    mask.appendChild(box);
    document.body.appendChild(mask);

    setTimeout(function () { mask.classList.add('show'); okBtn.focus(); }, 15);

    var closed = false;
    function finish(confirmed) {
      if (closed) return;
      closed = true;
      document.removeEventListener('keydown', onKey);
      mask.classList.remove('show');
      setTimeout(function () { if (mask.parentNode) mask.parentNode.removeChild(mask); }, 200);
      if (confirmed) {
        if (typeof opts.onOk === 'function') opts.onOk();
      } else {
        if (typeof opts.onCancel === 'function') opts.onCancel();
      }
    }

    function onKey(e) {
      if (e.key === 'Escape') finish(false);
    }
    document.addEventListener('keydown', onKey);
    closeBtn.onclick = function () { finish(false); };
    if (cancelBtn) cancelBtn.onclick = function () { finish(false); };
    okBtn.onclick = function () { finish(true); };
    mask.onclick = function (e) { if (e.target === mask) finish(false); };
  }

  function gggAlert(message, options) {
    options = options || {};
    if (typeof options === 'function') options = { onOk: options };
    openModal({
      isConfirm: false,
      message: message,
      title: options.title || '温馨提示',
      type: options.type || 'info',
      okText: options.okText || '知道了',
      onOk: options.onOk
    });
  }

  function gggConfirm(message, onOk, options) {
    options = options || {};
    openModal({
      isConfirm: true,
      message: message,
      title: options.title || '确认操作',
      type: options.type || 'warning',
      okText: options.okText || '确定',
      cancelText: options.cancelText || '取消',
      onOk: onOk,
      onCancel: options.onCancel
    });
  }

  window.gggToast = gggToast;
  window.gggAlert = gggAlert;
  window.gggConfirm = gggConfirm;
})(window, document);
