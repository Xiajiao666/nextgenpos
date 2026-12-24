/* NextGenPos POS 主流程验证版前端（原生 JS，无构建依赖） */
const state = {
  products: [],
  cart: new Map(),       // productId -> qty
  payType: 'CASH',
  holds: [],
  orders: [],
  returns: [],
  selectedOrderId: null,
  returnOrderId: null,
  returnQty: new Map(),  // orderItemId -> qty
  pendingHoldId: null,   // 取单后待结算的挂单 id；非空时结算走 POST /api/holds/{id}/checkout
  pendingHoldNo: null,
};

const $ = sel => document.querySelector(sel);
const $$ = sel => Array.from(document.querySelectorAll(sel));
const money = n => '¥' + Number(n || 0).toFixed(2);
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

async function api(path, options = {}) {
  const res = await fetch(path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
    body: options.body ? JSON.stringify(options.body) : undefined,
  });
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;
  if (!res.ok) {
    throw new Error(data?.message || ('请求失败 HTTP ' + res.status));
  }
  return data;
}

let toastTimer;
function toast(msg, isError = false) {
  const el = $('#toast');
  el.textContent = msg;
  el.className = 'show' + (isError ? ' error' : '');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { el.className = ''; }, 2600);
}

/* ---------------- 时钟 ---------------- */
setInterval(() => {
  $('#clock').textContent = new Date().toLocaleString('zh-CN', { hour12: false });
}, 1000);
$('#clock').textContent = new Date().toLocaleString('zh-CN', { hour12: false });

/* ---------------- Tab 切换 ---------------- */
$$('.tab').forEach(btn => btn.addEventListener('click', () => switchTab(btn.dataset.tab)));

function switchTab(name) {
  $$('.tab').forEach(b => b.classList.toggle('active', b.dataset.tab === name));
  $$('.page').forEach(p => p.classList.toggle('active', p.id === 'page-' + name));
  if (name === 'holds') loadHolds();
  if (name === 'orders') loadOrdersAndReturns();
  if (name === 'dashboard') loadDashboard();
}

/* ---------------- 商品与购物车 ---------------- */
async function loadProducts(keyword = '') {
  state.products = await api('/api/products' + (keyword ? '?keyword=' + encodeURIComponent(keyword) : ''));
  renderProducts();
}

function renderProducts() {
  $('#productGrid').innerHTML = state.products.map(p => `
    <div class="product-card" data-testid="product-card" data-id="${p.id}">
      <span class="cat-tag">${esc(p.category || '未分类')}</span>
      <div class="sku">${esc(p.sku)}</div>
      <div class="pname">${esc(p.name)}</div>
      <div class="meta">
        <span class="price"><small>¥</small>${Number(p.price).toFixed(2)}</span>
        <span class="stock">库存 ${p.stock}</span>
      </div>
    </div>`).join('');
  $$('#productGrid .product-card').forEach(card =>
    card.addEventListener('click', () => addToCart(Number(card.dataset.id))));
}

/* 取单结算期间购物车以原挂单明细为准，阻止会导致前后端金额/明细不一致的改动 */
function holdEditBlocked() {
  if (state.pendingHoldId != null) {
    toast('正在结算挂单 ' + (state.pendingHoldNo || '') + '，商品以原挂单为准；如需调整请取消后重新开单', true);
    return true;
  }
  return false;
}

function addToCart(productId) {
  if (holdEditBlocked()) return;
  const p = state.products.find(x => x.id === productId);
  if (!p) return;
  const qty = state.cart.get(productId) || 0;
  if (qty + 1 > p.stock) { toast('商品「' + p.name + '」库存不足', true); return; }
  state.cart.set(productId, qty + 1);
  renderCart();
}

function changeQty(productId, delta) {
  if (holdEditBlocked()) return;
  const p = state.products.find(x => x.id === productId);
  const qty = (state.cart.get(productId) || 0) + delta;
  if (qty <= 0) state.cart.delete(productId);
  else {
    if (p && qty > p.stock) { toast('商品「' + p.name + '」库存不足', true); return; }
    state.cart.set(productId, qty);
  }
  renderCart();
}

function cartLines() {
  return [...state.cart.entries()].map(([pid, qty]) => {
    const p = state.products.find(x => x.id === pid) || { id: pid, name: '商品#' + pid, price: 0, sku: '', stock: 0 };
    return { p, qty, subtotal: Number(p.price) * qty };
  });
}

function cartTotal() {
  return cartLines().reduce((s, l) => s + l.subtotal, 0);
}

function renderCart() {
  const lines = cartLines();
  $('#cartCountHint').textContent = lines.length ? `共 ${lines.reduce((s, l) => s + l.qty, 0)} 件` : '';
  $('#cartList').innerHTML = lines.length ? lines.map(l => `
    <div class="cart-row" data-id="${l.p.id}">
      <div>
        <div class="cname">${esc(l.p.name)}</div>
        <div class="cprice">${esc(l.p.sku)} · 单价 ${money(l.p.price)}</div>
      </div>
      <div class="right">
        <div class="qty-box">
          <button data-act="minus" data-testid="qty-minus">−</button>
          <span class="qty">${l.qty}</span>
          <button data-act="plus" data-testid="qty-plus">＋</button>
        </div>
        <div style="margin-top:6px"><span class="subtotal">${money(l.subtotal)}</span>
          <button class="remove" data-act="remove">移除</button></div>
      </div>
    </div>`).join('') : '<div class="cart-empty">购物车为空，点击左侧商品开始收银</div>';

  $$('#cartList .cart-row').forEach(row => {
    const id = Number(row.dataset.id);
    row.querySelector('[data-act="minus"]').addEventListener('click', () => changeQty(id, -1));
    row.querySelector('[data-act="plus"]').addEventListener('click', () => changeQty(id, 1));
    row.querySelector('[data-act="remove"]').addEventListener('click', () => {
      if (holdEditBlocked()) return;
      state.cart.delete(id);
      renderCart();
    });
  });

  const total = cartTotal();
  $('#cartTotal').textContent = money(total);
  const tendered = Number($('#cashTendered').value) || 0;
  const change = state.payType === 'CASH' && tendered > 0 ? tendered - total : 0;
  $('#changeLine').innerHTML = state.payType === 'CASH'
    ? (tendered > 0 ? `实收 ${money(tendered)}，找零 <b>${money(Math.max(change, 0))}</b>${tendered < total ? '（实收不足）' : ''}` : '请输入实收现金，或点击下方快捷金额')
    : '扫码支付：演示环境不产生真实资金流动';
  $('#btnCheckout').disabled = lines.length === 0 || (state.payType === 'CASH' && tendered < total);
  $('#btnCheckout').textContent = { CASH: '现金结算', WECHAT: '微信收款', ALIPAY: '支付宝收款' }[state.payType];
}

/* 支付方式 */
$$('.pay-type').forEach(btn => btn.addEventListener('click', () => {
  state.payType = btn.dataset.pay;
  $$('.pay-type').forEach(b => b.classList.toggle('active', b === btn));
  $('#cashBox').classList.toggle('show', state.payType === 'CASH');
  renderCart();
}));
$('#cashTendered').addEventListener('input', renderCart);

/* 快捷现金 */
[10, 20, 50, 100].forEach(v => {
  const b = document.createElement('button');
  b.textContent = v + ' 元';
  b.addEventListener('click', () => { $('#cashTendered').value = v; renderCart(); });
  $('#quickCash').appendChild(b);
});

$('#productSearch').addEventListener('input', e => loadProducts(e.target.value));

function cashierName() {
  return $('#cashierInput').value.trim() || '收银员';
}

/* ---------------- 挂单 ---------------- */
$('#btnHold').addEventListener('click', async () => {
  if (state.pendingHoldId != null) {
    toast('当前购物车来自挂单 ' + state.pendingHoldNo + '，请先完成取单结算', true);
    return;
  }
  const items = cartLines().map(l => ({ productId: l.p.id, quantity: l.qty }));
  if (!items.length) return toast('购物车为空，不能挂单', true);
  try {
    const order = await api('/api/holds', { method: 'POST', body: { cashier: cashierName(), items } });
    state.cart.clear();
    $('#cashTendered').value = '';
    renderCart();
    toast('已挂单：' + order.orderNo);
    refreshHoldBadge();
  } catch (e) { toast(e.message, true); }
});

async function refreshHoldBadge() {
  state.holds = await api('/api/holds');
  const badge = $('#holdBadge');
  if (state.holds.length) {
    badge.style.display = 'inline-block';
    badge.textContent = state.holds.length;
  } else badge.style.display = 'none';
}

async function loadHolds() {
  state.holds = await api('/api/holds');
  refreshHoldBadge();
  $('#holdEmpty').style.display = state.holds.length ? 'none' : 'block';
  $('#holdTbody').innerHTML = state.holds.map(o => `
    <tr data-id="${o.id}">
      <td><b>${esc(o.orderNo)}</b></td>
      <td class="muted">${fmtTime(o.createdAt)}</td>
      <td>${esc(o.cashier)}</td>
      <td>${o.items.map(i => `${esc(i.productName)} ×${i.quantity}`).join('，')}</td>
      <td class="right-align"><b>${money(o.totalAmount)}</b></td>
      <td>
        <button class="btn-sm primary" data-hold-checkout="${o.id}">取单结算</button>
        <button class="btn-sm danger" data-hold-cancel="${o.id}">取消</button>
      </td>
    </tr>`).join('');
  $$('[data-hold-checkout]').forEach(b => b.addEventListener('click', () => resumeHold(Number(b.dataset.holdCheckout))));
  $$('[data-hold-cancel]').forEach(b => b.addEventListener('click', async () => {
    if (!confirm('确定取消该挂单吗？')) return;
    const cancelId = Number(b.dataset.holdCancel);
    await api('/api/holds/' + cancelId, { method: 'DELETE' });
    if (state.pendingHoldId === cancelId) {
      state.pendingHoldId = null;
      state.pendingHoldNo = null;
      state.cart.clear();
      $('#resumeHint').style.display = 'none';
      renderCart();
    }
    toast('挂单已取消');
    loadHolds();
  }));
}

async function resumeHold(id) {
  const order = state.holds.find(o => o.id === id) || await api('/api/orders/' + id);
  state.pendingHoldId = order.id;
  state.pendingHoldNo = order.orderNo;
  state.cart = new Map(order.items.map(i => [i.productId, i.quantity]));
  // 挂单商品可能不在当前搜索结果中，补进商品缓存以渲染名称价格
  for (const i of order.items) {
    if (!state.products.find(p => p.id === i.productId)) {
      state.products.push({ id: i.productId, sku: i.productSku, name: i.productName, category: i.category, price: i.unitPrice, stock: 999 });
    }
  }
  $('#cashTendered').value = '';
  switchTab('cashier');
  renderCart();
  const hint = $('#resumeHint');
  hint.style.display = 'block';
  hint.innerHTML = '正在取单结算挂单 <b>' + esc(order.orderNo) + '</b>，商品与金额以原挂单为准';
  toast('已取单：' + order.orderNo + '，确认后结算');
}

/* ---------------- 结算 ---------------- */
$('#btnCheckout').addEventListener('click', async () => {
  const lines = cartLines();
  if (!lines.length) return;
  const payType = state.payType;
  const cashTendered = payType === 'CASH'
    ? Number($('#cashTendered').value) || 0
    : Number(cartTotal().toFixed(2));
  try {
    let order;
    if (state.pendingHoldId != null) {
      // 取单结算：核销原挂单（后端按挂单明细完成支付与扣库存，不另建销售单）
      order = await api('/api/holds/' + state.pendingHoldId + '/checkout', {
        method: 'POST',
        body: { payType, cashTendered },
      });
    } else {
      order = await api('/api/sales', {
        method: 'POST',
        body: {
          cashier: cashierName(),
          items: lines.map(l => ({ productId: l.p.id, quantity: l.qty })),
          payType,
          cashTendered,
        },
      });
    }
    state.cart.clear();
    state.pendingHoldId = null;
    state.pendingHoldNo = null;
    $('#resumeHint').style.display = 'none';
    $('#cashTendered').value = '';
    renderCart();
    await loadProducts($('#productSearch').value);
    showSuccess(order);
    refreshHoldBadge();
  } catch (e) { toast(e.message, true); }
});

function showSuccess(o) {
  $('#successSub').textContent = `销售单 ${o.orderNo} 已落库，${payLabel(o.payType)}收款，库存已在同一事务内扣减`;
  $('#successReceipt').innerHTML = `
    <div class="rrow"><span>应收合计</span><b>${money(o.totalAmount)}</b></div>
    <div class="rrow"><span>支付方式</span><span>${payLabel(o.payType)}</span></div>
    ${o.payType === 'CASH' ? `<div class="rrow"><span>实收现金</span><span>${money(o.cashTendered)}</span></div>
    <div class="rrow"><span>找零</span><span class="chg">${money(o.changeDue)}</span></div>` : ''}
    <div class="rrow total"><span>支付状态</span><span style="color:var(--primary-dark)">已支付 · ${fmtTime(o.paidAt)}</span></div>`;
  $('#successModal').classList.add('show');
}
$('#btnSuccessDone').addEventListener('click', () => $('#successModal').classList.remove('show'));

function payLabel(t) { return { CASH: '现金', WECHAT: '微信', ALIPAY: '支付宝' }[t] || t; }
function statusLabel(s) {
  return { HELD: '挂单中', PAID: '已支付', PARTIALLY_RETURNED: '部分退货', RETURNED: '全额退货', CANCELLED: '已取消' }[s] || s;
}
function fmtTime(t) { return t ? String(t).replace('T', ' ').substring(0, 19) : '—'; }

/* ---------------- 订单与退货 ---------------- */
async function loadOrdersAndReturns() {
  const kw = $('#orderSearch').value;
  state.orders = await api('/api/orders' + (kw ? '?keyword=' + encodeURIComponent(kw) : ''));
  state.returns = await api('/api/returns');
  renderOrders();
  renderReturns();
  if (state.selectedOrderId) renderDetail(state.selectedOrderId);
}

function renderOrders() {
  $('#orderTbody').innerHTML = state.orders.map(o => `
    <tr class="clickable ${o.id === state.selectedOrderId ? 'selected' : ''}" data-order="${o.id}" data-testid="order-row">
      <td><b>${esc(o.orderNo)}</b></td>
      <td class="muted">${fmtTime(o.paidAt || o.createdAt)}</td>
      <td>${esc(o.cashier)}</td>
      <td>${o.items.map(i => `${esc(i.productName)}×${i.quantity}`).join('，')}</td>
      <td class="right-align"><b>${money(o.totalAmount)}</b></td>
      <td><span class="pay-tag">${o.payType ? payLabel(o.payType) : '—'}</span></td>
      <td><span class="tag ${o.status}">${statusLabel(o.status)}</span></td>
    </tr>`).join('');
  $$('#orderTbody [data-order]').forEach(tr =>
    tr.addEventListener('click', () => { state.selectedOrderId = Number(tr.dataset.order); renderOrders(); renderDetail(state.selectedOrderId); }));
}

function renderDetail(id) {
  const o = state.orders.find(x => x.id === id);
  if (!o) return;
  $('#orderDetailPanel').style.display = 'block';
  $('#detailOrderNo').textContent = o.orderNo;
  const returnedQty = o.items.reduce((s, i) => s + (i.returnedQuantity || 0), 0);
  $('#detailKv').innerHTML = `
    <div class="kv"><div class="k">订单状态</div><div class="v"><span class="tag ${o.status}">${statusLabel(o.status)}</span></div></div>
    <div class="kv"><div class="k">应收金额</div><div class="v">${money(o.totalAmount)}</div></div>
    <div class="kv"><div class="k">支付方式</div><div class="v" style="font-size:14px">${o.payType ? payLabel(o.payType) : '未结算'}</div></div>
    <div class="kv"><div class="k">累计退货</div><div class="v" style="font-size:14px">${returnedQty} 件</div></div>`;
  $('#detailTbody').innerHTML = o.items.map(i => `
    <tr>
      <td>${esc(i.productName)}<div class="muted">${esc(i.productSku || '')}</div></td>
      <td>${money(i.unitPrice)}</td>
      <td>${i.quantity}</td>
      <td>${money(i.subtotal)}</td>
      <td>${i.returnedQuantity || 0}</td>
      <td class="right-align">${(i.quantity - (i.returnedQuantity || 0)) > 0
        ? `<button class="btn-sm ghost" data-return-item="${i.id}">退货</button>` : '<span class="muted">已退完</span>'}</td>
    </tr>`).join('');
  $$('#detailTbody [data-return-item]').forEach(b =>
    b.addEventListener('click', () => openReturnModal(o.id, Number(b.dataset.returnItem))));
  $('#btnOpenReturn').onclick = () => openReturnModal(o.id, null);
}

$('#btnCloseDetail').addEventListener('click', () => {
  state.selectedOrderId = null;
  $('#orderDetailPanel').style.display = 'none';
  renderOrders();
});

$('#orderSearch').addEventListener('input', () => loadOrdersAndReturns());

function renderReturns() {
  $('#returnEmpty').style.display = state.returns.length ? 'none' : 'block';
  $('#returnTbody').innerHTML = state.returns.map(r => `
    <tr>
      <td><b>${esc(r.returnNo)}</b></td>
      <td>${esc(r.saleOrderNo || r.saleId)}</td>
      <td class="muted">${fmtTime(r.createdAt)}</td>
      <td>${esc(r.operator)}</td>
      <td>${r.items.map(i => `${esc(i.productName)}×${i.quantity}`).join('，')}</td>
      <td class="right-align"><b style="color:var(--danger)">-${money(r.totalRefund)}</b></td>
      <td><span class="pay-tag">${r.refund ? (r.refund.refundType === 'CASH' ? '现金退款' : '原路退回（模拟）') : '—'}</span></td>
      <td class="muted">${esc(r.reason || '—')}</td>
    </tr>`).join('');
}

/* ---------------- 退货弹窗 ---------------- */
function openReturnModal(orderId, focusItemId) {
  const o = state.orders.find(x => x.id === orderId);
  if (!o || !['PAID', 'PARTIALLY_RETURNED'].includes(o.status)) {
    toast('该订单当前状态不允许退货', true);
    return;
  }
  state.returnOrderId = orderId;
  state.returnQty = new Map();
  $('#returnModalOrder').textContent = '原单 ' + o.orderNo;
  $('#returnReason').value = '';
  $('#returnLines').innerHTML = o.items.map(i => {
    const returnable = i.quantity - (i.returnedQuantity || 0);
    if (returnable <= 0) return '';
    return `
    <div class="return-line" data-item="${i.id}">
      <div><b>${esc(i.productName)}</b><div class="muted">${esc(i.productSku || '')} · 单价 ${money(i.unitPrice)} · 购买 ${i.quantity} · 已退 ${i.returnedQuantity || 0}</div></div>
      <input type="number" min="0" max="${returnable}" value="${focusItemId === i.id ? 1 : 0}" data-return-qty="${i.id}" data-testid="return-qty-input">
      <div class="maxq">可退 ${returnable} 件</div>
    </div>`;
  }).join('');
  $$('[data-return-qty]').forEach(inp => inp.addEventListener('input', () => {
    state.returnQty.set(Number(inp.dataset.returnQty), Number(inp.value) || 0);
  }));
  // 初始化 Map
  $$('[data-return-qty]').forEach(inp => state.returnQty.set(Number(inp.dataset.returnQty), Number(inp.value) || 0));
  $('#returnModal').classList.add('show');
}

$('#btnCancelReturn').addEventListener('click', () => $('#returnModal').classList.remove('show'));

$('#btnSubmitReturn').addEventListener('click', async () => {
  const items = [...state.returnQty.entries()]
    .filter(([, q]) => q > 0)
    .map(([orderItemId, quantity]) => ({ orderItemId, quantity }));
  if (!items.length) return toast('请至少填写一行退货数量', true);
  try {
    const ret = await api('/api/returns', {
      method: 'POST',
      body: {
        saleId: state.returnOrderId,
        reason: $('#returnReason').value,
        operator: $('#returnOperator').value.trim() || '值班经理',
        items,
      },
    });
    $('#returnModal').classList.remove('show');
    toast('退货成功：' + ret.returnNo + '，退款 ' + money(ret.totalRefund));
    await loadOrdersAndReturns();
  } catch (e) { toast(e.message, true); }
});

/* ---------------- 仪表盘 ---------------- */
async function loadDashboard() {
  const d = await api('/api/dashboard');
  $('#kpiGrid').innerHTML = `
    <div class="kpi"><div class="k">今日销售额</div><div class="v">${money(d.todaySales)}</div><div class="sub">${d.todayOrderCount} 笔今日订单</div></div>
    <div class="kpi"><div class="k">累计成交额</div><div class="v">${money(d.grossSales)}</div><div class="sub">${d.orderCount} 笔已支付订单</div></div>
    <div class="kpi"><div class="k">平均客单价</div><div class="v">${money(d.avgOrderAmount)}</div><div class="sub">成交额 / 订单数</div></div>
    <div class="kpi warn"><div class="k">累计退款</div><div class="v">${money(d.refundedAmount)}</div><div class="sub">${d.returnCount} 笔退货单</div></div>
    <div class="kpi"><div class="k">净销售额</div><div class="v">${money(d.netSales)}</div><div class="sub">成交额 − 退款</div></div>`;

  const maxAmt = Math.max(1, ...d.trendAmount.map(Number));
  $('#trendChart').innerHTML = d.trendLabels.map((label, i) => {
    const amt = Number(d.trendAmount[i]);
    const h = Math.max(2, Math.round(amt / maxAmt * 180));
    return `<div class="bar-col">
      <span class="bv">${amt > 0 ? amt.toFixed(0) : ''}</span>
      <div class="bar" style="height:${h}px" title="${label} 成交额 ${money(amt)} / ${d.trendCount[i]} 笔"></div>
      <span class="bl">${label}</span>
    </div>`;
  }).join('');

  const cats = Object.entries(d.categoryAmount || {});
  const maxCat = Math.max(1, ...cats.map(([, v]) => Number(v)));
  $('#categoryBars').innerHTML = cats.length ? cats.map(([name, v]) => `
    <div class="hbar-row">
      <span>${esc(name)}</span>
      <div class="hbar-track"><div class="hbar-fill" style="width:${(Number(v) / maxCat * 100).toFixed(1)}%"></div></div>
      <span class="hbar-val">${money(v)}</span>
    </div>`).join('') : '<div class="muted">暂无数据</div>';

  $('#topProducts').innerHTML = (d.topProducts || []).map((p, i) => `
    <div class="top-row">
      <span class="top-rank">${i + 1}</span>
      <span><span class="tname">${esc(p.name)}</span><div class="tmeta">售出 ${p.quantity} 件</div></span>
      <span class="tamt">${money(p.amount)}</span>
    </div>`).join('') || '<div class="muted">暂无数据</div>';
}

/* ---------------- 启动 ---------------- */
(async function init() {
  try {
    await loadProducts();
    await refreshHoldBadge();
  } catch (e) {
    toast('初始化失败：' + e.message, true);
  }
})();

/* 供自动化脚本调用 */
window.posApp = { switchTab, loadProducts, loadOrdersAndReturns, loadDashboard, state };
