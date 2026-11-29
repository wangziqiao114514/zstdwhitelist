/* app.js — 轻量前端工具（替代 layui，无第三方依赖） */
(function (w) {
  'use strict';

  const $ = (sel, root) => (root || document).querySelector(sel);
  const $$ = (sel, root) => Array.from((root || document).querySelectorAll(sel));

  function toast(msg, type) {
    let wrap = $('.toast-wrap');
    if (!wrap) {
      wrap = document.createElement('div');
      wrap.className = 'toast-wrap';
      document.body.appendChild(wrap);
    }
    const el = document.createElement('div');
    el.className = 'toast' + (type ? ' ' + type : '');
    el.textContent = msg;
    wrap.appendChild(el);
    setTimeout(() => el.remove(), 2600);
  }

  async function api(path, opt) {
    opt = opt || {};
    let url = path;
    if (opt.query) {
      const q = new URLSearchParams();
      Object.keys(opt.query).forEach(k => {
        const v = opt.query[k];
        if (v !== undefined && v !== null && v !== '') q.append(k, v);
      });
      const s = q.toString();
      if (s) url += (url.includes('?') ? '&' : '?') + s;
    }
    const init = { method: opt.method || 'GET', headers: {} };
    if (opt.body !== undefined) {
      init.headers['Content-Type'] = 'application/json';
      init.body = JSON.stringify(opt.body);
    }
    let res, data = null;
    try {
      res = await fetch(url, init);
    } catch (e) {
      toast('网络异常，请重试', 'bad');
      throw e;
    }
    if (res.status === 401 || res.status === 403) {
      toast('登录已失效，请重新登录', 'bad');
      setTimeout(() => location.href = '/admin/login', 900);
      throw new Error('unauthorized');
    }
    try { data = await res.json(); } catch (e) { data = {}; }
    if (!res.ok && data && !data.code) {
      toast('请求失败（' + res.status + '）', 'bad');
      throw new Error('http ' + res.status);
    }
    if (data && data.code !== undefined && data.code !== 200) {
      toast(data.msg || '操作失败', 'bad');
      throw new Error(data.msg || 'error');
    }
    return data || {};
  }

  function esc(s) {
    return String(s === undefined || s === null ? '' : s)
      .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
  }

  const STATUS = {
    1: { text: '已通过', cls: 'ok' },
    2: { text: '待审核', cls: 'warn' },
    3: { text: '已拒绝', cls: 'bad' }
  };
  function badge(status) {
    const s = STATUS[status] || { text: '未知', cls: '' };
    return '<span class="badge ' + s.cls + '">' + s.text + '</span>';
  }

  function fmtDate(v) {
    if (!v) return '—';
    const d = new Date(v);
    if (isNaN(d)) return esc(v);
    const p = n => String(n).padStart(2, '0');
    return d.getFullYear() + '-' + p(d.getMonth() + 1) + '-' + p(d.getDate()) +
      ' ' + p(d.getHours()) + ':' + p(d.getMinutes());
  }

  function renderPager(el, state, onChange) {
    const total = state.total || 0;
    const size = state.size || 10;
    const page = state.page || 1;
    const pages = Math.max(1, Math.ceil(total / size));
    el.innerHTML =
      '<div class="pager-info">共 ' + total + ' 条 · 第 ' + page + '/' + pages + ' 页</div>' +
      '<div class="pager-btns">' +
      '<button class="btn sm" data-p="' + (page - 1) + '"' + (page <= 1 ? ' disabled' : '') + '>上一页</button>' +
      '<button class="btn sm" data-p="' + (page + 1) + '"' + (page >= pages ? ' disabled' : '') + '>下一页</button>' +
      '</div>';
    $$('button[data-p]', el).forEach(b => b.onclick = () => {
      const p = Number(b.dataset.p);
      if (p >= 1 && p <= pages && p !== page) onChange(p);
    });
  }

  function openModal(opt) {
    const mask = document.createElement('div');
    mask.className = 'modal-mask open';
    mask.innerHTML =
      '<div class="modal' + (opt.wide ? ' wide' : '') + '">' +
      '<div class="modal-head"><div class="modal-title">' + esc(opt.title || '') + '</div>' +
      '<button class="btn ghost sm" data-x>✕</button></div>' +
      '<div class="modal-body">' + (opt.html || '') + '</div>' +
      '<div class="modal-foot">' +
      '<button class="btn" data-x>取消</button>' +
      (opt.okText === false ? '' : '<button class="btn primary" data-ok>' + esc(opt.okText || '确定') + '</button>') +
      '</div></div>';
    document.body.appendChild(mask);
    const close = () => mask.remove();
    $$('[data-x]', mask).forEach(b => b.onclick = close);
    const okBtn = $('[data-ok]', mask);
    if (okBtn) okBtn.onclick = async () => {
      if (!opt.onOk) return close();
      okBtn.disabled = true;
      try {
        const r = await opt.onOk(mask);
        if (r !== false) close();
      } finally { okBtn.disabled = false; }
    };
    if (opt.onOpen) opt.onOpen(mask);
    return { el: mask, close };
  }

  function confirmBox(msg, onOk) {
    return openModal({
      title: '请确认', html: '<p style="margin:4px 0 6px;color:var(--text-2)">' + esc(msg) + '</p>',
      okText: '确认', onOk
    });
  }

  function qs(name) {
    return new URLSearchParams(location.search).get(name);
  }

  w.UI = { $, $$, toast, api, esc, badge, fmtDate, renderPager, openModal, confirmBox, qs };
})(window);
