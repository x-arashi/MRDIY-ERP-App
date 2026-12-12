package com.erpmrdiy.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyPermanentlyInvalidatedException;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.GeolocationPermissions;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class MainActivity extends Activity {

    // ===== PENGATURAN UTAMA =====
    static final String START_URL = "https://iderp.mrdiy.com/LandingPage.aspx";
    static final String PRIVACY_URL = "";
    static final String CONTACT_EMAIL = "";
    static final String DESKTOP_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
    static final int DESKTOP_WIDTH = 1280;
    static final String VERSION_NAME = "1.5.0";
    static final boolean MUSIC_LOOP = true;
    static final String PREFS_NAME = "erp";
    static final String KEY_ALIAS = "erp_login_key";
    static final String TRANSFORMATION = "AES/GCM/NoPadding";
    // ===========================

    static final int MP = ViewGroup.LayoutParams.MATCH_PARENT;
    static final int WC = ViewGroup.LayoutParams.WRAP_CONTENT;
    static final int REQ_FILE = 1;
    static final int REQ_GEO = 2;
    static final int REQ_MEDIA = 3;

    static final String HOOK_JS =
            "(function(){if(window.__erpHook)return;window.__erpHook=true;" +
            "function grab(f){try{var p=f&&f.querySelector?f.querySelector('input[type=password]'):null;" +
            "if(!p||!p.value)return;var u='';var ins=f.querySelectorAll('input');" +
            "for(var i=0;i<ins.length;i++){var t=(ins[i].type||'text').toLowerCase();" +
            "if(ins[i]===p)break;if(t==='text'||t==='email'||t==='tel'||t==='number')u=ins[i].value;}" +
            "ErpBridge.onLogin(u,p.value);}catch(x){}}" +
            "document.addEventListener('submit',function(e){grab(e.target);},true);" +
            "document.addEventListener('click',function(e){var b=e.target&&e.target.closest?e.target.closest('button,input[type=submit]'):null;" +
            "if(b&&b.form)grab(b.form);},true);})();";

    // ===== FITUR CARI BANYAK (Stock Enquiry) =====
    static final String MULTI_SEARCH_JS =
            "(function () {\n" +
            "if (window.__msLoaded) return;\n" +
            "window.__msLoaded = true;\n" +
            "var KEY = 'ms_state_v1', TIMEOUT = 7000, POLL = 250;\n" +
            "var HEADS = ['Plu Code', 'Description', 'UOM', 'Balance', 'Commit In', 'Transit In', 'Order Quantity', 'Normal Level'];\n" +
            "var B = window.ErpBridge, FOLLOW = Node.DOCUMENT_POSITION_FOLLOWING;\n" +
            "var st = (function () { try { return JSON.parse(localStorage.getItem(KEY)); } catch (e) { return null; } })() ||\n" +
            "{ codes: [], i: 0, rows: [], heads: HEADS, running: false, phase: 'fill', pre: '', t0: 0, ts: 0, draft: '' };\n" +
            "if (st.running && Date.now() - st.ts > 60000) st.running = false;\n" +
            "var fresh = st.running && st.phase === 'wait', freshT = Date.now();\n" +
            "function save() { st.ts = Date.now(); try { localStorage.setItem(KEY, JSON.stringify(st)); } catch (e) {} }\n" +
            "function txt(e) { return (e.textContent || '').replace(/\\s+/g, ' ').trim(); }\n" +
            "function vis(e) { return !!(e.offsetWidth || e.offsetHeight || e.getClientRects().length); }\n" +
            "function norm(s) { return String(s).replace(/\\s/g, '').toLowerCase(); }\n" +
            "function findInput() {\n" +
            "var n = document.querySelectorAll('label,td,th,span,div,b,strong'), lab = null, i;\n" +
            "for (i = 0; i < n.length; i++)\n" +
            "if (n[i].children.length <= 1 && /^product code\\s*:?$/i.test(txt(n[i])) && vis(n[i])) { lab = n[i]; break; }\n" +
            "if (!lab) return null;\n" +
            "var inp = document.querySelectorAll('input');\n" +
            "for (i = 0; i < inp.length; i++) {\n" +
            "var t = (inp[i].type || 'text').toLowerCase();\n" +
            "if ((t === 'text' || t === 'search') && !inp[i].readOnly && !inp[i].disabled && vis(inp[i]) &&\n" +
            "(lab.compareDocumentPosition(inp[i]) & FOLLOW)) return inp[i];\n" +
            "}\n" +
            "return null;\n" +
            "}\n" +
            "function findBtn(inp) {\n" +
            "var l = document.querySelectorAll('button,input[type=button],input[type=submit],a');\n" +
            "for (var i = 0; i < l.length; i++) {\n" +
            "var e = l[i], t = e.tagName === 'INPUT' ? e.value : txt(e);\n" +
            "if (/^search$/i.test((t || '').trim()) && vis(e) && (inp.compareDocumentPosition(e) & FOLLOW)) return e;\n" +
            "}\n" +
            "return null;\n" +
            "}\n" +
            "function readRes() {\n" +
            "var c = document.querySelectorAll('th,td'), h = null, i;\n" +
            "for (i = 0; i < c.length; i++) if (/^plu code$/i.test(txt(c[i])) && vis(c[i])) { h = c[i]; break; }\n" +
            "if (!h) return null;\n" +
            "var hr = h.parentElement;\n" +
            "function vc(tr) { return [].filter.call(tr.children, vis); }\n" +
            "var heads = vc(hr).map(txt), n = heads.length;\n" +
            "var tb = hr.closest('table'), rows = document.querySelectorAll('tr'), seen = false;\n" +
            "for (i = 0; i < rows.length; i++) {\n" +
            "var r = rows[i];\n" +
            "if (r === hr) { seen = true; continue; }\n" +
            "if (!seen || r.querySelector('th')) continue;\n" +
            "var t = vc(r);\n" +
            "if (t.length < 3 || /no records/i.test(txt(r))) continue;\n" +
            "if (t.length === n || r.closest('table') === tb) return { heads: heads, vals: t.map(txt) };\n" +
            "}\n" +
            "return null;\n" +
            "}\n" +
            "function setVal(inp, v) {\n" +
            "var old = inp.getAttribute('inputmode');\n" +
            "inp.setAttribute('inputmode', 'none');\n" +
            "try { inp.focus(); inp.select(); document.execCommand('insertText', false, v); } catch (e) {}\n" +
            "if (inp.value !== v) {\n" +
            "var d = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value');\n" +
            "d.set.call(inp, v);\n" +
            "['input', 'keyup'].forEach(function (t) { inp.dispatchEvent(new Event(t, { bubbles: true })); });\n" +
            "}\n" +
            "inp.dispatchEvent(new Event('change', { bubbles: true }));\n" +
            "inp.blur();\n" +
            "if (old === null) inp.removeAttribute('inputmode'); else inp.setAttribute('inputmode', old);\n" +
            "}\n" +
            "function pad(a) { while (a.length < st.heads.length) a.push(''); return a; }\n" +
            "function done(vals) { fresh = false; st.rows.push(vals); st.i++; st.phase = 'fill'; st.t0 = 0; save(); render(); setTimeout(step, 100); }\n" +
            "function stop(msg) { st.running = false; save(); render(msg); }\n" +
            "function step() {\n" +
            "if (!st.running) return;\n" +
            "if (st.i >= st.codes.length) { st.running = false; save(); return render('Selesai: ' + st.rows.length + ' kode'); }\n" +
            "var code = st.codes[st.i];\n" +
            "if (st.phase === 'fill') {\n" +
            "var inp = findInput(), btn = inp && findBtn(inp);\n" +
            "if (!btn) {\n" +
            "if (!st.t0) { st.t0 = Date.now(); save(); }\n" +
            "if (Date.now() - st.t0 > 15000) return stop('Kolom Product Code / tombol Search tidak ketemu. Buka menu Stock Enquiry dulu.');\n" +
            "return setTimeout(step, 500);\n" +
            "}\n" +
            "fresh = false;\n" +
            "var p = readRes(); st.pre = p ? p.vals.join('|') : '';\n" +
            "st.phase = 'wait'; st.t0 = Date.now(); save();\n" +
            "setVal(inp, code);\n" +
            "return setTimeout(function () {\n" +
            "if (inp.value !== code) setVal(inp, code);\n" +
            "btn.click(); render(); setTimeout(step, POLL);\n" +
            "}, 300);\n" +
            "}\n" +
            "var r = readRes();\n" +
            "if (r && (norm(r.vals[0]) === norm(code) || r.vals.join('|') !== st.pre)) {\n" +
            "if (r.heads.length) st.heads = r.heads;\n" +
            "return done(pad(r.vals));\n" +
            "}\n" +
            "if (Date.now() - st.t0 > TIMEOUT || (fresh && Date.now() - freshT > 2500)) return done(pad([code, 'TIDAK DITEMUKAN']));\n" +
            "setTimeout(step, POLL);\n" +
            "}\n" +
            "var fab, panel, ta, status, wrap, bStart, bStop;\n" +
            "function el(t, s, x) { var e = document.createElement(t); if (s) e.style.cssText = s; if (x != null) e.textContent = x; return e; }\n" +
            "function mk(label, color, fn) {\n" +
            "var b = el('button', 'font-size:1em;padding:.6em .9em;margin:.2em;border:0;border-radius:.4em;color:#fff;background:' + color, label);\n" +
            "b.onclick = fn; return b;\n" +
            "}\n" +
            "function tsv() { return [st.heads.join('\\t')].concat(st.rows.map(function (r) { return r.join('\\t'); })).join('\\n'); }\n" +
            "function csv() {\n" +
            "function q(v) { return '\"' + String(v).replace(/\"/g, '\"\"') + '\"'; }\n" +
            "return [st.heads].concat(st.rows).map(function (r) { return r.map(q).join(','); }).join('\\r\\n');\n" +
            "}\n" +
            "function copyTxt() {\n" +
            "var x = el('textarea', 'position:fixed;opacity:0'); x.value = tsv(); document.body.appendChild(x); x.select();\n" +
            "var ok = false; try { ok = document.execCommand('copy'); } catch (e) {} x.remove();\n" +
            "render(ok ? 'Tersalin ke clipboard' : 'Gagal menyalin');\n" +
            "}\n" +
            "function saveCsv() {\n" +
            "if (!st.rows.length) return render('Belum ada hasil.');\n" +
            "if (B && B.saveExport) B.saveExport('csv', csv(), st.rows.length); else render('Simpan CSV tidak tersedia.');\n" +
            "}\n" +
            "function parseCsv(text) {\n" +
            "text = text.replace(/^\\uFEFF/, '');\n" +
            "var lines = text.split(/\\r?\\n/).filter(function (l) { return l.trim(); });\n" +
            "if (!lines.length) return [];\n" +
            "var d = [';', '\\t', ','].filter(function (x) { return lines[0].indexOf(x) >= 0; })[0] || ',';\n" +
            "function cells(l) { return l.split(d).map(function (c) { return c.replace(/^\\s*\"|\"\\s*$/g, '').trim(); }); }\n" +
            "var first = cells(lines[0]), idx = 0, from = 0, k;\n" +
            "for (k = 0; k < first.length; k++) if (/plu|sku|kode|code|barcode|product/i.test(first[k])) { idx = k; from = 1; break; }\n" +
            "if (!from && first[0] && !/\\d/.test(first[0])) from = 1;\n" +
            "return lines.slice(from).map(function (l) { return cells(l)[idx]; }).filter(Boolean);\n" +
            "}\n" +
            "function loadFile(f) {\n" +
            "if (!f) return;\n" +
            "var rd = new FileReader();\n" +
            "rd.onload = function () {\n" +
            "var c = parseCsv(String(rd.result || ''));\n" +
            "if (!c.length) return render('Tidak ada kode di file itu.');\n" +
            "ta.value = (ta.value.trim() ? ta.value.trim() + '\\n' : '') + c.join('\\n') + '\\n';\n" +
            "st.draft = ta.value; save(); render(c.length + ' kode dimuat dari ' + f.name);\n" +
            "};\n" +
            "rd.onerror = function () { render('Gagal membaca file.'); };\n" +
            "rd.readAsText(f);\n" +
            "}\n" +
            "function openP() { panel.style.display = 'block'; fab.style.display = 'none'; render(); }\n" +
            "function closeP() { panel.style.display = 'none'; }\n" +
            "function start() {\n" +
            "var c = []; ta.value.split(/[\\s,;]+/).forEach(function (s) { if (s && c.indexOf(s) < 0) c.push(s); });\n" +
            "if (!c.length) return render('Masukkan kode produk dulu.');\n" +
            "if (!findInput()) return render('Buka menu Stock Enquiry dulu.');\n" +
            "st.heads = HEADS.slice(); st.codes = c; st.i = 0; st.rows = []; st.running = true; st.phase = 'fill'; st.t0 = 0; save(); render(); step();\n" +
            "}\n" +
            "function render(msg) {\n" +
            "if (!panel) return;\n" +
            "bStart.disabled = st.running; bStop.style.display = st.running ? '' : 'none';\n" +
            "status.textContent = msg || (st.running ? 'Mencari ' + Math.min(st.i + 1, st.codes.length) + ' / ' + st.codes.length + ' ...' : (st.rows.length ? st.rows.length + ' hasil' : ''));\n" +
            "wrap.innerHTML = '';\n" +
            "if (!st.rows.length) return;\n" +
            "var bi = -1; st.heads.forEach(function (h, k) { if (/balance/i.test(h)) bi = k; });\n" +
            "var tb = el('table', 'border-collapse:collapse;width:100%'), tr = el('tr');\n" +
            "st.heads.forEach(function (h) { tr.appendChild(el('th', 'border:1px solid #ccc;padding:.3em;background:#eee;white-space:nowrap;text-align:left', h)); });\n" +
            "tb.appendChild(tr);\n" +
            "st.rows.forEach(function (r) {\n" +
            "var row = el('tr', r[1] === 'TIDAK DITEMUKAN' ? 'background:#fff3e0' : '');\n" +
            "r.forEach(function (v, k) {\n" +
            "var s = 'border:1px solid #ccc;padding:.3em;white-space:nowrap';\n" +
            "if (k === bi && v !== '' && parseFloat(String(v).replace(/,/g, '')) <= 0) s += ';color:#c62828;font-weight:bold';\n" +
            "row.appendChild(el('td', s, v));\n" +
            "});\n" +
            "tb.appendChild(row);\n" +
            "});\n" +
            "wrap.appendChild(tb);\n" +
            "}\n" +
            "function build() {\n" +
            "fab = mk('\\uD83D\\uDD0E Cari Banyak', '#8B4C08', openP);\n" +
            "fab.style.cssText += ';position:fixed;right:3vw;bottom:3vw;z-index:2147483000;font-size:3.4vw;display:none;box-shadow:0 2px 8px rgba(0,0,0,.4)';\n" +
            "panel = el('div', 'display:none;position:fixed;left:0;top:0;width:100%;height:100%;box-sizing:border-box;overflow:auto;background:#fff;color:#222;z-index:2147483001;padding:2vw;font:3.4vw/1.35 sans-serif');\n" +
            "var hd = el('div', 'display:flex;justify-content:space-between;align-items:center;font-weight:bold;font-size:1.2em;margin-bottom:.4em');\n" +
            "hd.appendChild(el('span', '', 'Cari Banyak - Stock Enquiry')); hd.appendChild(mk('X', '#777', closeP));\n" +
            "ta = el('textarea', 'width:100%;box-sizing:border-box;height:9em;font-size:1em;padding:.4em;border:1px solid #999');\n" +
            "ta.placeholder = 'Tempel kode produk, satu per baris (boleh dipisah koma/spasi)';\n" +
            "ta.value = st.draft || ''; ta.oninput = function () { st.draft = ta.value; save(); };\n" +
            "var r1 = el('div', 'margin:.3em 0');\n" +
            "bStart = mk('\\u25B6 Mulai Cari', '#2e7d32', start);\n" +
            "bStop = mk('\\u25A0 Stop', '#c62828', function () { stop('Dihentikan'); });\n" +
            "var fi = el('input', 'display:none'); fi.type = 'file'; fi.accept = '.csv,.txt,text/csv,text/plain';\n" +
            "fi.onchange = function () { loadFile(fi.files && fi.files[0]); fi.value = ''; };\n" +
            "r1.appendChild(mk('\\uD83D\\uDCC2 Upload CSV', '#1565c0', function () { fi.click(); }));\n" +
            "r1.appendChild(fi); r1.appendChild(bStart); r1.appendChild(bStop);\n" +
            "status = el('div', 'margin:.3em 0;font-weight:bold');\n" +
            "wrap = el('div', 'overflow-x:auto');\n" +
            "var r2 = el('div', 'margin:.5em 0');\n" +
            "r2.appendChild(mk('Salin', '#555', copyTxt));\n" +
            "r2.appendChild(mk('Simpan CSV', '#555', saveCsv));\n" +
            "r2.appendChild(mk('Hapus hasil', '#555', function () { st.rows = []; st.codes = []; st.i = 0; save(); render(); }));\n" +
            "[hd, ta, r1, status, wrap, r2].forEach(function (x) { panel.appendChild(x); });\n" +
            "document.body.appendChild(fab); document.body.appendChild(panel);\n" +
            "setInterval(function () { fab.style.display = (panel.style.display !== 'block' && findInput()) ? '' : 'none'; }, 1500);\n" +
            "if (st.running) { openP(); step(); } else render();\n" +
            "}\n" +
            "build();\n" +
            "})();\n";

    static final String TABLE_CORE_JS =
            "function clean(s){return (s||'').replace(/\\u00a0/g,' ').replace(/\\r?\\n|\\r/g,' ').replace(/\\s+/g,' ').trim();}" +
            "function isVisible(el){" +
            "  if(!el)return false;" +
            "  var st=window.getComputedStyle(el);" +
            "  if(st.display==='none'||st.visibility==='hidden'||parseFloat(st.opacity)===0)return false;" +
            "  var r=el.getBoundingClientRect();" +
            "  return r.width>0 && r.height>0;" +
            "}" +
            "function findDataTable(){" +
            "  var best=null,maxScore=0;" +
            "  var tbs=document.querySelectorAll('table');" +
            "  for(var i=0;i<tbs.length;i++){" +
            "    var tb=tbs[i];" +
            "    if(!isVisible(tb))continue;" +
            "    var rows=tb.querySelectorAll('tr');" +
            "    var valid=0;" +
            "    for(var r=0;r<rows.length;r++){" +
            "      if(rows[r].querySelector('table'))continue;" +
            "      var cells=rows[r].children;" +
            "      if(cells.length>=2){" +
            "        var txt=clean(rows[r].innerText);" +
            "        if(!/of\\s+\\d+\\s+pages/i.test(txt))valid++;" +
            "      }" +
            "    }" +
            "    if(valid>maxScore){maxScore=valid;best=tb;}" +
            "  }" +
            "  return best;" +
            "}" +
            "function getHeaders(dataTb){" +
            "  if(!dataTb)return [];" +
            "  var ths=dataTb.querySelectorAll('thead th, thead td, tr th');" +
            "  if(ths.length>=2){" +
            "    var h=[];" +
            "    for(var i=0;i<ths.length;i++){var t=clean(ths[i].innerText);if(t)h.push(t);}" +
            "    if(h.length>=2)return h;" +
            "  }" +
            "  var sampleRow=null;" +
            "  var dRows=dataTb.querySelectorAll('tr');" +
            "  for(var r=0;r<dRows.length;r++){" +
            "    if(!dRows[r].querySelector('table') && !dRows[r].querySelector('th') && dRows[r].children.length>=2){" +
            "      var jt=clean(dRows[r].innerText);" +
            "      if(!/of\\s+\\d+\\s+pages/i.test(jt)){sampleRow=dRows[r];break;}" +
            "    }" +
            "  }" +
            "  var colCount=sampleRow?sampleRow.children.length:0;" +
            "  var allTbs=Array.from(document.querySelectorAll('table'));" +
            "  var idx=allTbs.indexOf(dataTb);" +
            "  for(var i=idx-1;i>=Math.max(0,idx-6);i--){" +
            "    var cand=allTbs[i];" +
            "    if(!isVisible(cand))continue;" +
            "    var cRows=cand.querySelectorAll('tr');" +
            "    for(var r=cRows.length-1;r>=0;r--){" +
            "      if(cRows[r].querySelector('table'))continue;" +
            "      var cells=cRows[r].children;" +
            "      if(colCount>0 && cells.length===colCount){" +
            "        var arr=[],nonEmpty=0;" +
            "        for(var c=0;c<cells.length;c++){var t=clean(cells[c].innerText);arr.push(t);if(t)nonEmpty++;}" +
            "        if(nonEmpty>=2)return arr;" +
            "      }" +
            "    }" +
            "  }" +
            "  var fb=[];" +
            "  for(var k=1;k<=Math.max(colCount,2);k++)fb.push('Kolom_'+k);" +
            "  return fb;" +
            "}" +
            "function extractRows(dataTb, expectedCols){" +
            "  var out=[];" +
            "  if(!dataTb)return out;" +
            "  var rows=dataTb.querySelectorAll('tr');" +
            "  for(var r=0;r<rows.length;r++){" +
            "    if(rows[r].querySelector('table'))continue;" +
            "    if(rows[r].querySelector('th'))continue;" +
            "    var cells=rows[r].children;" +
            "    if(cells.length<2)continue;" +
            "    if(expectedCols>0 && cells.length!==expectedCols)continue;" +
            "    var rowArr=[],hasVal=false;" +
            "    for(var c=0;c<cells.length;c++){" +
            "      var v=clean(cells[c].innerText);" +
            "      if(v)hasVal=true;" +
            "      rowArr.push(v);" +
            "    }" +
            "    var joined=rowArr.join(' ');" +
            "    if(/of\\s+\\d+\\s+pages/i.test(joined) || /^\\s*\\d+\\s+2\\s+3\\s+4/i.test(joined))continue;" +
            "    if(hasVal)out.push(rowArr);" +
            "  }" +
            "  return out;" +
            "}" +
            "function getPageInfo(){" +
            "  var txt=document.body?document.body.innerText:'';" +
            "  var m=txt.match(/(\\d+)\\s+of\\s+(\\d+)\\s+pages/i)||txt.match(/Page\\s+(\\d+)\\s+of\\s+(\\d+)/i);" +
            "  if(m)return {cur:parseInt(m[1],10),total:parseInt(m[2],10)};" +
            "  return {cur:1,total:1};" +
            "}" +
            "function clickPage(targetPage){" +
            "  var candidates=document.querySelectorAll('a, button, input[type=button], td, span, div');" +
            "  for(var i=0;i<candidates.length;i++){" +
            "    var el=candidates[i];" +
            "    if(!isVisible(el))continue;" +
            "    if(el.children && el.children.length>2)continue;" +
            "    var t=clean(el.innerText||el.value||'');" +
            "    if(t===String(targetPage)){" +
            "      var pageTxt=document.body.innerText||'';" +
            "      if(/of\\s+\\d+\\s+pages/i.test(pageTxt)){el.click();return true;}" +
            "    }" +
            "  }" +
            "  for(var i=0;i<candidates.length;i++){" +
            "    var el=candidates[i];" +
            "    if(!isVisible(el))continue;" +
            "    var t=clean(el.innerText||el.value||'');" +
            "    var title=(el.getAttribute('title')||el.getAttribute('alt')||el.getAttribute('aria-label')||'').toLowerCase();" +
            "    if(t==='>' || t==='Next' || title.indexOf('next')!==-1){" +
            "      if(!el.disabled && !/disabled/i.test(el.className||'')){el.click();return true;}" +
            "    }" +
            "  }" +
            "  return false;" +
            "}" +
            "async function collectAllPages(onProg){" +
            "  var firstTb=findDataTable();" +
            "  if(!firstTb)return null;" +
            "  var headers=getHeaders(firstTb);" +
            "  var expectedCols=headers.length;" +
            "  var allRows=[];" +
            "  var seenSig={};" +
            "  var initInfo=getPageInfo();" +
            "  var totalPages=Math.min(Math.max(initInfo.total,1),500);" +
            "  for(var p=1;p<=totalPages;p++){" +
            "    if(p>1){" +
            "      var prevSig=allRows.length>0?allRows[allRows.length-1].join('|'):'';" +
            "      var moved=clickPage(p);" +
            "      if(!moved)break;" +
            "      var changed=false;" +
            "      for(var w=0;w<60;w++){" +
            "        await new Promise(res=>setTimeout(res,250));" +
            "        var nowInfo=getPageInfo();" +
            "        var nowTb=findDataTable();" +
            "        var nowRows=extractRows(nowTb, expectedCols);" +
            "        var nowLast=nowRows.length>0?nowRows[nowRows.length-1].join('|'):'';" +
            "        if(nowInfo.cur===p || (nowLast && nowLast!==prevSig)){changed=true;break;}" +
            "      }" +
            "      if(!changed)break;" +
            "    }" +
            "    var curInfo=getPageInfo();" +
            "    if(onProg)onProg('Memproses halaman '+(curInfo.cur||p)+' dari '+totalPages+'...');" +
            "    var tb=findDataTable();" +
            "    var pageRows=extractRows(tb, expectedCols);" +
            "    for(var r=0;r<pageRows.length;r++){" +
            "      var sig=pageRows[r].join('|');" +
            "      if(!seenSig[sig]){seenSig[sig]=true;allRows.push(pageRows[r]);}" +
            "    }" +
            "  }" +
            "  return {headers:headers,rows:allRows};" +
            "}";

    // Fitur khusus: menyatukan semua halaman pagination ke dalam 1 halaman di webview
    static final String MERGE_TO_ONE_PAGE_JS =
            "(async function(){" +
            "  if(window.__erpMerging){ErpBridge.onExportError('Sedang menyatukan halaman...');return;}" +
            "  window.__erpMerging=true;" +
            "  try{" +
            TABLE_CORE_JS +
            "    var res=await collectAllPages(function(m){ErpBridge.onExportProgress(m);});" +
            "    if(!res || res.rows.length===0){ErpBridge.onExportError('Tidak ada data untuk disatukan');window.__erpMerging=false;return;}" +
            "    var tb=findDataTable();" +
            "    if(!tb){ErpBridge.onExportError('Tabel target tidak ditemukan');window.__erpMerging=false;return;}" +
            "    var tbody=tb.querySelector('tbody')||tb;" +
            "    var oldRows=Array.from(tbody.querySelectorAll('tr'));" +
            "    for(var i=0;i<oldRows.length;i++){" +
            "      if(!oldRows[i].querySelector('table') && !oldRows[i].querySelector('th'))oldRows[i].remove();" +
            "    }" +
            "    for(var r=0;r<res.rows.length;r++){" +
            "      var tr=document.createElement('tr');" +
            "      for(var c=0;c<res.rows[r].length;c++){" +
            "        var td=document.createElement('td');" +
            "        td.textContent=res.rows[r][c];" +
            "        td.style.padding='6px 8px';" +
            "        td.style.borderBottom='1px solid #e5e7eb';" +
            "        tr.appendChild(td);" +
            "      }" +
            "      tbody.appendChild(tr);" +
            "    }" +
            "    var allNodes=document.querySelectorAll('div, span, td, p, a');" +
            "    for(var i=0;i<allNodes.length;i++){" +
            "      var el=allNodes[i];" +
            "      if(el.children && el.children.length>4)continue;" +
            "      var tx=clean(el.innerText||'');" +
            "      if(/\\d+\\s+of\\s+\\d+\\s+pages/i.test(tx) && tx.length<80){" +
            "        el.textContent='1 of 1 pages ('+res.rows.length+' items - digabung)';" +
            "      }" +
            "    }" +
            "    ErpBridge.onExportProgress('Berhasil jadi 1 halaman ('+res.rows.length+' item)');" +
            "  }catch(err){" +
            "    ErpBridge.onExportError('Gagal menyatukan halaman: '+(err.message||err));" +
            "  }finally{" +
            "    window.__erpMerging=false;" +
            "  }" +
            "})";

    static final String EXPORT_ALL_PAGES_JS =
            "(async function(fmt){" +
            "  if(window.__erpExporting){ErpBridge.onExportError('Proses download sedang berjalan...');return;}" +
            "  window.__erpExporting=true;" +
            "  try{" +
            TABLE_CORE_JS +
            "    var res=await collectAllPages(function(m){ErpBridge.onExportProgress(m);});" +
            "    if(!res || res.rows.length===0){ErpBridge.onExportError('Tidak ada baris data yang berhasil diambil');window.__erpExporting=false;return;}" +
            "    var headers=res.headers, allRows=res.rows;" +
            "    if(fmt==='csv'){" +
            "      function escCsv(v){return '\"'+String(v||'').replace(/\"/g,'\"\"')+'\"';}" +
            "      var csvLines=['sep=,'];" +
            "      csvLines.push(headers.map(escCsv).join(','));" +
            "      for(var i=0;i<allRows.length;i++)csvLines.push(allRows[i].map(escCsv).join(','));" +
            "      ErpBridge.saveExport('csv', csvLines.join('\\r\\n'), allRows.length);" +
            "    }else{" +
            "      function escHtml(v){return String(v||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');}" +
            "      var sb=['<html xmlns:o=\"urn:schemas-microsoft-com:office:office\" xmlns:x=\"urn:schemas-microsoft-com:office:excel\" xmlns=\"http://www.w3.org/TR/REC-html40\">'];" +
            "      sb.push('<head><meta charset=\"UTF-8\"><style>table{border-collapse:collapse;font-family:Calibri,Arial,sans-serif;font-size:11pt;}th{background:#1F4E78;color:#FFFFFF;font-weight:bold;border:1px solid #BFBFBF;padding:6px 8px;text-align:left;}td{border:1px solid #D9D9D9;padding:5px 8px;mso-number-format:\"\\@\";}</style></head><body><table>');" +
            "      sb.push('<thead><tr>'+headers.map(h=>'<th>'+escHtml(h)+'</th>').join('')+'</tr></thead><tbody>');" +
            "      for(var i=0;i<allRows.length;i++){" +
            "        sb.push('<tr>'+allRows[i].map(c=>'<td>'+escHtml(c)+'</td>').join('')+'</tr>');" +
            "      }" +
            "      sb.push('</tbody></table></body></html>');" +
            "      ErpBridge.saveExport('xls', sb.join(''), allRows.length);" +
            "    }" +
            "  }catch(err){" +
            "    ErpBridge.onExportError('Gagal export: '+(err.message||err));" +
            "  }finally{" +
            "    window.__erpExporting=false;" +
            "  }" +
            "})";

    private interface BioResult {
        void ok(Cipher c);
    }

    private WebView web;
    private ProgressBar progress;
    private View scrim;
    private View drawerView;
    private ImageView splash;
    private TextView modeItem;
    private TextView musicItem;
    private MediaPlayer music;

    private boolean drawerOpen = false;
    private boolean desktop = false;
    private boolean musicOn = true;
    private boolean minElapsed = false;
    private boolean pageLoaded = false;
    private boolean splashGone = false;
    private boolean autoPromptDone = false;
    private String defaultUA;
    private String pendingUser = "";
    private String pendingPass = "";

    private ValueCallback<Uri[]> fileCb;
    private GeolocationPermissions.Callback geoCb;
    private String geoOrigin;
    private PermissionRequest mediaReq;

    private final Handler h = new Handler(Looper.getMainLooper());

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN |
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        );
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams wlp = getWindow().getAttributes();
            wlp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(wlp);
        }

        desktop = prefs().getBoolean("desktop", false);
        musicOn = prefs().getBoolean("music", true);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#0A101C"));

        root.addView(buildContent(), new FrameLayout.LayoutParams(MP, MP));

        scrim = new View(this);
        scrim.setBackgroundColor(Color.parseColor("#99000000"));
        scrim.setAlpha(0f);
        scrim.setVisibility(View.GONE);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { closeDrawer(); }
        });
        root.addView(scrim, new FrameLayout.LayoutParams(MP, MP));

        drawerView = buildDrawer();
        FrameLayout.LayoutParams drawerLp = new FrameLayout.LayoutParams(dp(300), MP);
        drawerView.setTranslationX(-dp(300));
        root.addView(drawerView, drawerLp);

        splash = buildSplash();
        root.addView(splash, new FrameLayout.LayoutParams(MP, MP));

        setContentView(root);
        setupWeb();
        setupMusic();
        web.loadUrl(START_URL);

        h.postDelayed(new Runnable() {
            @Override public void run() {
                minElapsed = true;
                tryHideSplash();
            }
        }, 1500);

        h.postDelayed(new Runnable() {
            @Override public void run() {
                minElapsed = true;
                pageLoaded = true;
                tryHideSplash();
            }
        }, 6000);
    }

    private View buildContent() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(Color.parseColor("#8A4B08"));
        topBar.setPadding(dp(8), dp(6), dp(8), dp(6));

        TextView menuBtn = new TextView(this);
        menuBtn.setText("\u2630");
        menuBtn.setTextColor(Color.WHITE);
        menuBtn.setTextSize(21f);
        menuBtn.setGravity(Gravity.CENTER);
        menuBtn.setClickable(true);
        menuBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openDrawer(); }
        });

        TextView title = new TextView(this);
        title.setText("ERP MR DIY");
        title.setTextColor(Color.WHITE);
        title.setTextSize(17f);
        title.setTypeface(null, Typeface.BOLD);

        TextView reloadBtn = new TextView(this);
        reloadBtn.setText("\u21BB");
        reloadBtn.setTextColor(Color.WHITE);
        reloadBtn.setTextSize(21f);
        reloadBtn.setGravity(Gravity.CENTER);
        reloadBtn.setClickable(true);
        reloadBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { web.reload(); }
        });

        topBar.addView(menuBtn, new LinearLayout.LayoutParams(dp(48), dp(44)));
        topBar.addView(title, new LinearLayout.LayoutParams(0, WC, 1f));
        topBar.addView(reloadBtn, new LinearLayout.LayoutParams(dp(48), dp(44)));
        container.addView(topBar);

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setVisibility(View.GONE);
        container.addView(progress, new LinearLayout.LayoutParams(MP, dp(3)));

        web = new WebView(this);
        web.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        container.addView(web, new LinearLayout.LayoutParams(MP, 0, 1f));
        return container;
    }

    private View buildDrawer() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.parseColor("#1B1F2A"));
        scroll.setClickable(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(24), dp(16), dp(22));

        LinearLayout headerCard = new LinearLayout(this);
        headerCard.setOrientation(LinearLayout.VERTICAL);
        headerCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        headerCard.setBackground(makeCardBg("#2A303E", "#3B4254", 20));

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        ImageView logoView = new ImageView(this);
        logoView.setLayoutParams(new LinearLayout.LayoutParams(dp(52), dp(52)));
        logoView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        try {
            InputStream in = getAssets().open("splash.jpg");
            Bitmap bmp = BitmapFactory.decodeStream(in);
            in.close();
            logoView.setImageBitmap(bmp);
        } catch (Exception ignored) {}

        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));

        TextView speedBadge = new TextView(this);
        speedBadge.setText("\u26A1 4.0 GHz BOOST");
        speedBadge.setTextColor(Color.parseColor("#6EE7B7"));
        speedBadge.setTextSize(11f);
        speedBadge.setTypeface(null, Typeface.BOLD);
        speedBadge.setPadding(dp(10), dp(5), dp(10), dp(5));
        speedBadge.setBackground(makeCardBg("#183A2E", "#2F7A5D", 12));

        topRow.addView(logoView);
        topRow.addView(spacer);
        topRow.addView(speedBadge);

        TextView headerTitle = new TextView(this);
        headerTitle.setText("ERP MR DIY");
        headerTitle.setTextColor(Color.parseColor("#E6EAF2"));
        headerTitle.setTextSize(16f);
        headerTitle.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(WC, WC);
        titleLp.topMargin = dp(12);
        headerTitle.setLayoutParams(titleLp);

        headerCard.addView(topRow);
        headerCard.addView(headerTitle);
        root.addView(headerCard);

        root.addView(makeSectionLabel("TINDAKAN CEPAT"));
        LinearLayout quickGroup = new LinearLayout(this);
        quickGroup.setOrientation(LinearLayout.VERTICAL);
        quickGroup.setPadding(dp(10), dp(10), dp(10), dp(10));
        quickGroup.setBackground(makeCardBg("#242936", "#323848", 18));

        quickGroup.addView(makeMenuRow("\u2302", "Beranda", "#2E3444", "#464F66", new View.OnClickListener() {
            @Override public void onClick(View v) {
                closeDrawer();
                web.loadUrl(START_URL);
            }
        }));

        modeItem = makeMenuRow("", "", "#254636", "#3B7A57", new View.OnClickListener() {
            @Override public void onClick(View v) { toggleMode(); }
        });
        updateModeItem();
        quickGroup.addView(modeItem);

        quickGroup.addView(makeMenuRow("\u21BB", "Muat Ulang", "#2E3444", "#464F66", new View.OnClickListener() {
            @Override public void onClick(View v) {
                closeDrawer();
                web.reload();
            }
        }));

        musicItem = makeMenuRow("", "", "#254636", "#3B7A57", new View.OnClickListener() {
            @Override public void onClick(View v) { toggleMusic(); }
        });
        updateMusicItem();
        quickGroup.addView(musicItem);

        quickGroup.addView(makeMenuRow("\uD83D\uDD10", "Login Sidik Jari", "#2E3444", "#464F66", new View.OnClickListener() {
            @Override public void onClick(View v) {
                closeDrawer();
                loginWithFingerprint();
            }
        }));

        quickGroup.addView(makeMenuRow("\uD83D\uDDD1", "Hapus Login Tersimpan", "#2E3444", "#464F66", new View.OnClickListener() {
            @Override public void onClick(View v) {
                closeDrawer();
                clearSaved(true);
            }
        }));

        root.addView(quickGroup);

        root.addView(makeSectionLabel("EXPORT & DOWNLOAD"));
        LinearLayout exportGroup = new LinearLayout(this);
        exportGroup.setOrientation(LinearLayout.VERTICAL);
        exportGroup.setPadding(dp(10), dp(10), dp(10), dp(10));
        exportGroup.setBackground(makeCardBg("#242936", "#323848", 18));

        exportGroup.addView(makeMenuRow("\u26A1", "Satukan 1 Halaman", "#3B2F1A", "#8A6220", new View.OnClickListener() {
            @Override public void onClick(View v) {
                closeDrawer();
                mergePaginationToOnePage();
            }
        }));

        exportGroup.addView(makeMenuRow("\uD83D\uDCC4", "Download to CSV", "#263849", "#3B5B7A", new View.OnClickListener() {
            @Override public void onClick(View v) {
                closeDrawer();
                exportTable("csv");
            }
        }));

        exportGroup.addView(makeMenuRow("\uD83D\uDCCA", "Download to Excel", "#1F3D31", "#336B55", new View.OnClickListener() {
            @Override public void onClick(View v) {
                closeDrawer();
                exportTable("xls");
            }
        }));

        exportGroup.addView(makeMenuRow("\uD83D\uDCD1", "Download to PDF", "#452B36", "#78465B", new View.OnClickListener() {
            @Override public void onClick(View v) {
                closeDrawer();
                exportToPdf();
            }
        }));

        root.addView(exportGroup);

        root.addView(makeSectionLabel("UTILITAS"));
        LinearLayout utilGroup = new LinearLayout(this);
        utilGroup.setOrientation(LinearLayout.VERTICAL);
        utilGroup.setPadding(dp(10), dp(10), dp(10), dp(10));
        utilGroup.setBackground(makeCardBg("#242936", "#323848", 18));

        if (!PRIVACY_URL.isEmpty()) {
            utilGroup.addView(makeMenuRow("\uD83D\uDD12", "Kebijakan Privasi", "#2E3444", "#464F66", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    closeDrawer();
                    web.loadUrl(PRIVACY_URL);
                }
            }));
        }

        if (!CONTACT_EMAIL.isEmpty()) {
            utilGroup.addView(makeMenuRow("\u2709", "Hubungi Kami", "#2E3444", "#464F66", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    closeDrawer();
                    try {
                        startActivity(new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + CONTACT_EMAIL)));
                    } catch (Exception ignored) {}
                }
            }));
        }

        utilGroup.addView(makeMenuRow("\u21AA", "Bagikan Aplikasi", "#2E3444", "#464F66", new View.OnClickListener() {
            @Override public void onClick(View v) {
                closeDrawer();
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_TEXT, "ERP MR DIY: " + START_URL);
                startActivity(Intent.createChooser(send, "Bagikan"));
            }
        }));

        TextView exitBtn = makeMenuRow("\u21E5", "Keluar dari Aplikasi", "#4A2730", "#7A3B4B", new View.OnClickListener() {
            @Override public void onClick(View v) { finishAffinity(); }
        });
        LinearLayout.LayoutParams exitLp = (LinearLayout.LayoutParams) exitBtn.getLayoutParams();
        exitLp.topMargin = dp(6);
        exitBtn.setLayoutParams(exitLp);
        utilGroup.addView(exitBtn);

        root.addView(utilGroup);

        TextView ver = new TextView(this);
        ver.setText("Versi " + VERSION_NAME + " \u2022 4.0 GHz Engine");
        ver.setTextColor(Color.parseColor("#9AA3B5"));
        ver.setTextSize(12f);
        ver.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams verLp = new LinearLayout.LayoutParams(MP, WC);
        verLp.topMargin = dp(18);
        ver.setLayoutParams(verLp);
        root.addView(ver);

        scroll.addView(root);
        return scroll;
    }

    private TextView makeSectionLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#8D96A8"));
        tv.setTextSize(11f);
        tv.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MP, WC);
        lp.topMargin = dp(16);
        lp.bottomMargin = dp(8);
        lp.leftMargin = dp(4);
        tv.setLayoutParams(lp);
        return tv;
    }

    private TextView makeMenuRow(String icon, String label, String fillHex, String strokeHex, View.OnClickListener listener) {
        TextView row = new TextView(this);
        row.setText(icon + "    " + label);
        row.setTextColor(Color.parseColor("#F3F6FA"));
        row.setTextSize(14f);
        row.setTypeface(null, Typeface.BOLD);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(13), dp(14), dp(13));
        row.setBackground(makeCardBg(fillHex, strokeHex, 14));
        row.setClickable(true);
        row.setOnClickListener(listener);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MP, WC);
        lp.bottomMargin = dp(6);
        row.setLayoutParams(lp);
        return row;
    }

    private GradientDrawable makeCardBg(String fillHex, String strokeHex, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(fillHex));
        gd.setStroke(dp(1), Color.parseColor(strokeHex));
        gd.setCornerRadius(dp(radiusDp));
        return gd;
    }

    private ImageView buildSplash() {
        ImageView iv = new ImageView(this);
        iv.setBackgroundColor(Color.parseColor("#0A101C"));
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setClickable(true);
        try {
            InputStream in = getAssets().open("splash.jpg");
            Bitmap bmp = BitmapFactory.decodeStream(in);
            in.close();
            iv.setImageBitmap(bmp);
        } catch (Exception ignored) {}
        return iv;
    }

    private void tryHideSplash() {
        if (splashGone || !minElapsed || !pageLoaded || splash == null) return;
        splashGone = true;
        splash.animate().alpha(0f).setDuration(250).withEndAction(new Runnable() {
            @Override public void run() {
                splash.setVisibility(View.GONE);
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            }
        }).start();
    }

    private void setupWeb() {
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setGeolocationEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        if (Build.VERSION.SDK_INT >= 26) {
            s.setSafeBrowsingEnabled(false);
        }
        defaultUA = s.getUserAgentString();
        applyMode();

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(web, true);

        web.addJavascriptInterface(new Bridge(), "ErpBridge");

        web.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String ua, String cd, String mime, long len) {
                try {
                    if (url.startsWith("blob:")) {
                        String js = "fetch('" + url + "').then(r=>r.blob()).then(b=>{var rd=new FileReader();" +
                                "rd.onloadend=function(){ErpBridge.saveBase64File(rd.result,'" +
                                URLUtil.guessFileName(url, cd, mime) + "');};rd.readAsDataURL(b);});";
                        web.evaluateJavascript(js, null);
                        return;
                    }
                    if (url.startsWith("data:")) {
                        saveBase64ToDownloads(url, URLUtil.guessFileName(url, cd, mime));
                        return;
                    }
                    DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
                    String filename = URLUtil.guessFileName(url, cd, mime);
                    String cookies = CookieManager.getInstance().getCookie(url);
                    if (cookies != null) req.addRequestHeader("Cookie", cookies);
                    req.addRequestHeader("User-Agent", ua);
                    req.setTitle(filename);
                    req.setDescription("Mengunduh file dari ERP MR DIY...");
                    req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, filename);
                    DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
                    if (dm != null) {
                        dm.enqueue(req);
                        toast("Mengunduh " + filename + " ke folder Downloads");
                    }
                } catch (Exception e) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (Exception ignored) {}
                }
            }
        });

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String u = request.getUrl().toString();
                if (u.startsWith("http://") || u.startsWith("https://")) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u)));
                    return true;
                } catch (Exception e) {
                    return false;
                }
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap fav) {
                progress.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progress.setVisibility(View.GONE);
                pageLoaded = true;
                tryHideSplash();
                handleLoginPage(view, url);
                view.evaluateJavascript(MULTI_SEARCH_JS, null);
                if (desktop) {
                    view.evaluateJavascript(
                            "(function(){var m=document.querySelector('meta[name=viewport]');" +
                            "if(!m){m=document.createElement('meta');m.name='viewport';document.head.appendChild(m);}" +
                            "m.setAttribute('content','width=" + DESKTOP_WIDTH + "');})();", null);
                }
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) {
                    String html = "<html><head><meta name='viewport' content='width=device-width,initial-scale=1'></head>" +
                            "<body style='font-family:sans-serif;background:#0A101C;color:#fff;text-align:center;padding-top:30vh'>" +
                            "<h2>Tidak bisa terhubung</h2><p>Periksa koneksi internet Anda.</p>" +
                            "<p><a style='color:#F5C518;font-size:18px' href='" + START_URL + "'>Coba lagi</a></p></body></html>";
                    v.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
                }
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progress.setVisibility(newProgress < 100 ? View.VISIBLE : View.GONE);
                progress.setProgress(newProgress);
            }

            @Override
            public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (fileCb != null) fileCb.onReceiveValue(null);
                fileCb = cb;
                try {
                    startActivityForResult(p.createIntent(), REQ_FILE);
                } catch (Exception e) {
                    fileCb = null;
                    return false;
                }
                return true;
            }

            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback cb) {
                if (Build.VERSION.SDK_INT < 23 ||
                        checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                        checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    cb.invoke(origin, true, false);
                } else {
                    geoCb = cb;
                    geoOrigin = origin;
                    requestPermissions(new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_GEO);
                }
            }

            @Override
            public void onPermissionRequest(final PermissionRequest r) {
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        boolean wantsCam = false;
                        for (String res : r.getResources()) {
                            if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(res)) wantsCam = true;
                        }
                        if (!wantsCam) {
                            r.deny();
                            return;
                        }
                        if (Build.VERSION.SDK_INT < 23 ||
                                checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                            r.grant(new String[]{PermissionRequest.RESOURCE_VIDEO_CAPTURE});
                        } else {
                            mediaReq = r;
                            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQ_MEDIA);
                        }
                    }
                });
            }
        });
    }

    // ===== FUNGSI SATUKAN 1 HALAMAN & EXPORT =====
    private void mergePaginationToOnePage() {
        if (web == null) return;
        toast("Menyatukan semua halaman jadi 1 halaman...");
        web.evaluateJavascript(MERGE_TO_ONE_PAGE_JS + "();", null);
    }

    private void exportTable(String ext) {
        if (web == null) return;
        toast("Mengambil semua halaman data...");
        web.evaluateJavascript(EXPORT_ALL_PAGES_JS + "('" + ext + "');", null);
    }

    private void exportToPdf() {
        if (web == null) return;
        try {
            PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
            if (printManager == null) {
                toast("Layanan cetak PDF tidak tersedia");
                return;
            }
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String jobName = "ERP_MRDIY_" + stamp;
            PrintDocumentAdapter printAdapter = web.createPrintDocumentAdapter(jobName);
            printManager.print(jobName, printAdapter, new PrintAttributes.Builder().build());
            toast("Pilih 'Simpan sebagai PDF' di menu cetak");
        } catch (Exception e) {
            toast("Gagal membuat PDF: " + e.getMessage());
        }
    }

    private void writeToDownloads(String filename, byte[] bytes, int rowCount) {
        try {
            File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, filename);
            FileOutputStream fos = new FileOutputStream(out);
            fos.write(bytes);
            fos.flush();
            fos.close();
            if (rowCount > 0) {
                toast("Selesai (" + rowCount + " baris): Downloads/" + filename);
            } else {
                toast("Tersimpan: Downloads/" + filename);
            }
        } catch (Exception e) {
            toast("Gagal menyimpan file: " + e.getMessage());
        }
    }

    private void saveBase64ToDownloads(String dataUrl, String filename) {
        try {
            int comma = dataUrl.indexOf(',');
            if (comma < 0) return;
            String base64 = dataUrl.substring(comma + 1);
            byte[] data = Base64.decode(base64, Base64.DEFAULT);
            writeToDownloads(filename, data, 0);
        } catch (Exception e) {
            toast("Gagal mengunduh data");
        }
    }

    private void handleLoginPage(WebView v, String url) {
        if (!isAppHost(url) || !bioSupported()) return;
        String lower = url == null ? "" : url.toLowerCase();
        boolean onLogin = lower.contains("login") || lower.contains("landingpage");
        if (!hasSaved() && !prefs().getBoolean("bio_declined", false)) {
            v.evaluateJavascript(HOOK_JS, null);
        }
        if (!onLogin && !pendingPass.isEmpty()) {
            promptEnable();
        } else if (onLogin && hasSaved() && !autoPromptDone) {
            autoPromptDone = true;
            loginWithFingerprint();
        }
    }

    private void fillLogin(String u, String p) {
        String js = "(function(u,p){function setv(el,v){var d=Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value');" +
                "d.set.call(el,v);el.dispatchEvent(new Event('input',{bubbles:true}));el.dispatchEvent(new Event('change',{bubbles:true}));}" +
                "var pw=document.querySelector('input[type=password]');if(!pw)return 'nopw';" +
                "var scope=pw.form||document;var ins=scope.querySelectorAll('input');var user=null;" +
                "for(var i=0;i<ins.length;i++){var t=(ins[i].type||'text').toLowerCase();" +
                "if(ins[i]===pw)break;if(t==='text'||t==='email'||t==='tel'||t==='number')user=ins[i];}" +
                "if(user)setv(user,u);setv(pw,p);" +
                "setTimeout(function(){var f=pw.form||document;var b=f.querySelector('button[type=submit],input[type=submit],button');" +
                "if(b){b.click();}else if(pw.form){pw.form.submit();}},300);return 'ok';})(" +
                JSONObject.quote(u) + "," + JSONObject.quote(p) + ");";
        web.evaluateJavascript(js, null);
    }

    private boolean bioSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P;
    }

    private boolean hasSaved() {
        SharedPreferences p = prefs();
        return p.contains("cred_ct") && p.contains("cred_iv");
    }

    private void clearSaved(boolean showToast) {
        prefs().edit().remove("cred_ct").remove("cred_iv").putBoolean("bio_declined", false).apply();
        deleteKey();
        if (showToast) toast("Login tersimpan dihapus");
    }

    private void deleteKey() {
        try {
            KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
            ks.load(null);
            if (ks.containsAlias(KEY_ALIAS)) ks.deleteEntry(KEY_ALIAS);
        } catch (Exception ignored) {}
    }

    private SecretKey getOrCreateKey() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias(KEY_ALIAS)) {
            return ((KeyStore.SecretKeyEntry) ks.getEntry(KEY_ALIAS, null)).getSecretKey();
        }
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        KeyGenParameterSpec.Builder b = new KeyGenParameterSpec.Builder(
                KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setUserAuthenticationRequired(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            b.setInvalidatedByBiometricEnrollment(true);
        }
        kg.init(b.build());
        return kg.generateKey();
    }

    private void promptEnable() {
        final String u = pendingUser;
        final String p = pendingPass;
        pendingUser = "";
        pendingPass = "";
        new AlertDialog.Builder(this)
                .setTitle("Login dengan sidik jari?")
                .setMessage("Simpan akun ini di HP (terenkripsi) supaya berikutnya cukup memakai sidik jari?")
                .setPositiveButton("Aktifkan", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { enrollFingerprint(u, p); }
                })
                .setNegativeButton("Nanti", null)
                .setNeutralButton("Jangan tanya lagi", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        prefs().edit().putBoolean("bio_declined", true).apply();
                    }
                })
                .show();
    }

    private void enrollFingerprint(final String user, final String pass) {
        if (!bioSupported()) {
            toast("Sidik jari memerlukan Android 9 ke atas");
            return;
        }
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
            authenticate(cipher, "Aktifkan login sidik jari", new BioResult() {
                @Override public void ok(Cipher cc) {
                    try {
                        JSONObject obj = new JSONObject();
                        obj.put("u", user == null ? "" : user);
                        obj.put("p", pass);
                        byte[] ct = cc.doFinal(obj.toString().getBytes(StandardCharsets.UTF_8));
                        prefs().edit()
                                .putString("cred_ct", Base64.encodeToString(ct, Base64.NO_WRAP))
                                .putString("cred_iv", Base64.encodeToString(cc.getIV(), Base64.NO_WRAP))
                                .putBoolean("bio_declined", false)
                                .apply();
                        toast("Login sidik jari aktif");
                    } catch (Exception e) {
                        toast("Gagal menyimpan login");
                    }
                }
            });
        } catch (KeyPermanentlyInvalidatedException e) {
            deleteKey();
            toast("Sidik jari di HP berubah. Login ulang lalu aktifkan lagi.");
        } catch (Exception e) {
            deleteKey();
            toast("Sidik jari / kunci layar belum diatur di HP ini");
        }
    }

    private void loginWithFingerprint() {
        if (!bioSupported()) {
            toast("Sidik jari memerlukan Android 9 ke atas");
            return;
        }
        if (!hasSaved()) {
            prefs().edit().putBoolean("bio_declined", false).apply();
            toast("Login seperti biasa dulu, lalu pilih Aktifkan saat ditanya");
            return;
        }
        try {
            byte[] iv = Base64.decode(prefs().getString("cred_iv", ""), Base64.NO_WRAP);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(128, iv));
            authenticate(cipher, "Login dengan sidik jari", new BioResult() {
                @Override public void ok(Cipher cc) {
                    try {
                        byte[] ct = Base64.decode(prefs().getString("cred_ct", ""), Base64.NO_WRAP);
                        String plain = new String(cc.doFinal(ct), StandardCharsets.UTF_8);
                        JSONObject obj = new JSONObject(plain);
                        fillLogin(obj.optString("u", ""), obj.optString("p", ""));
                    } catch (Exception e) {
                        toast("Gagal membaca login tersimpan");
                    }
                }
            });
        } catch (KeyPermanentlyInvalidatedException e) {
            clearSaved(false);
            toast("Sidik jari di HP berubah. Login ulang lalu aktifkan lagi.");
        } catch (Exception e) {
            toast("Login sidik jari tidak tersedia");
        }
    }

    private void authenticate(Cipher cipher, String subtitle, final BioResult callback) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return;
        BiometricPrompt.Builder pb = new BiometricPrompt.Builder(this)
                .setTitle("ERP MR DIY")
                .setSubtitle(subtitle)
                .setNegativeButton("Batal", getMainExecutor(), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {}
                });
        if (Build.VERSION.SDK_INT >= 30) {
            pb.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG);
        }
        BiometricPrompt bp = pb.build();
        bp.authenticate(
                new BiometricPrompt.CryptoObject(cipher),
                new CancellationSignal(),
                getMainExecutor(),
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationError(int errorCode, CharSequence errString) {
                        if (errorCode != 5 && errorCode != 10) {
                            toast(errString == null ? "Autentikasi dibatalkan" : errString.toString());
                        }
                    }

                    @Override
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        callback.ok(result.getCryptoObject().getCipher());
                    }
                });
    }

    private boolean isAppHost(String url) {
        if (url == null || url.isEmpty()) return false;
        String h1 = Uri.parse(url).getHost();
        String h2 = Uri.parse(START_URL).getHost();
        return h1 != null && h1.equalsIgnoreCase(h2);
    }

    private void toggleMode() {
        desktop = !desktop;
        prefs().edit().putBoolean("desktop", desktop).apply();
        applyMode();
        updateModeItem();
        closeDrawer();
        toast(desktop ? "Mode Web hidup" : "Mode Web mati");
        web.reload();
    }

    private void applyMode() {
        WebSettings s = web.getSettings();
        if (desktop) {
            s.setUserAgentString(DESKTOP_UA);
            s.setUseWideViewPort(true);
            s.setLoadWithOverviewMode(true);
            s.setSupportZoom(true);
            s.setBuiltInZoomControls(true);
            s.setDisplayZoomControls(false);
        } else {
            s.setUserAgentString(defaultUA);
            s.setUseWideViewPort(false);
            s.setLoadWithOverviewMode(false);
            s.setSupportZoom(false);
            s.setBuiltInZoomControls(false);
        }
    }

    private void updateModeItem() {
        if (modeItem == null) return;
        modeItem.setText("\uD83C\uDF10    Mode Web: " + (desktop ? "HIDUP" : "MATI"));
        modeItem.setBackground(desktop
                ? makeCardBg("#254636", "#3B7A57", 14)
                : makeCardBg("#2E3444", "#464F66", 14));
    }

    private void setupMusic() {
        try {
            int resId = getResources().getIdentifier("music", "raw", getPackageName());
            if (resId != 0) {
                music = MediaPlayer.create(this, resId);
                if (music != null) {
                    music.setLooping(MUSIC_LOOP);
                    music.setVolume(0.5f, 0.5f);
                }
            }
        } catch (Exception ignored) {}
    }

    private void toggleMusic() {
        musicOn = !musicOn;
        prefs().edit().putBoolean("music", musicOn).apply();
        if (musicOn) startMusic(); else pauseMusic();
        updateMusicItem();
    }

    private void startMusic() {
        if (musicOn && music != null && !music.isPlaying()) {
            music.start();
        }
    }

    private void pauseMusic() {
        if (music != null && music.isPlaying()) {
            music.pause();
        }
    }

    private void updateMusicItem() {
        if (musicItem == null) return;
        musicItem.setText("\u266B    Musik: " + (musicOn ? "HIDUP" : "MATI"));
        musicItem.setBackground(musicOn
                ? makeCardBg("#254636", "#3B7A57", 14)
                : makeCardBg("#2E3444", "#464F66", 14));
    }

    private void openDrawer() {
        if (drawerOpen) return;
        drawerOpen = true;
        scrim.setVisibility(View.VISIBLE);
        scrim.animate().alpha(1f).setDuration(180).start();
        drawerView.animate().translationX(0f).setDuration(200).start();
    }

    private void closeDrawer() {
        if (!drawerOpen) return;
        drawerOpen = false;
        scrim.animate().alpha(0f).setDuration(160).withEndAction(new Runnable() {
            @Override public void run() {
                if (!drawerOpen) scrim.setVisibility(View.GONE);
            }
        }).start();
        drawerView.animate().translationX(-dp(300)).setDuration(180).start();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_FILE && fileCb != null) {
            fileCb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
            fileCb = null;
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        boolean ok = false;
        for (int r : results) if (r == PackageManager.PERMISSION_GRANTED) ok = true;
        if (code == REQ_GEO && geoCb != null) {
            geoCb.invoke(geoOrigin, ok, false);
            geoCb = null;
        }
        if (code == REQ_MEDIA && mediaReq != null) {
            if (ok) mediaReq.grant(new String[]{PermissionRequest.RESOURCE_VIDEO_CAPTURE});
            else mediaReq.deny();
            mediaReq = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (drawerOpen) {
            closeDrawer();
        } else if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
        startMusic();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (web != null) web.onPause();
        pauseMusic();
        CookieManager.getInstance().flush();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (music != null) {
            music.release();
            music = null;
        }
    }

    public class Bridge {
        @JavascriptInterface
        public void onLogin(String user, String pass) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    if (pass == null || pass.isEmpty()) return;
                    if (!bioSupported() || hasSaved()) return;
                    if (prefs().getBoolean("bio_declined", false)) return;
                    if (!isAppHost(web.getUrl())) return;
                    pendingUser = user == null ? "" : user;
                    pendingPass = pass;
                }
            });
        }

        @JavascriptInterface
        public void onExportProgress(final String msg) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    toast(msg);
                }
            });
        }

        @JavascriptInterface
        public void saveExport(final String ext, final String content, final int rowCount) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                    String filename = "ERP_MRDIY_" + stamp + "." + ext;
                    byte[] bytes;
                    if ("csv".equalsIgnoreCase(ext)) {
                        byte[] bom = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
                        byte[] body = content.getBytes(StandardCharsets.UTF_8);
                        bytes = new byte[bom.length + body.length];
                        System.arraycopy(bom, 0, bytes, 0, bom.length);
                        System.arraycopy(body, 0, bytes, bom.length, body.length);
                    } else {
                        bytes = content.getBytes(StandardCharsets.UTF_8);
                    }
                    writeToDownloads(filename, bytes, rowCount);
                }
            });
        }

        @JavascriptInterface
        public void saveBase64File(final String dataUrl, final String filename) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    saveBase64ToDownloads(dataUrl, filename);
                }
            });
        }

        @JavascriptInterface
        public void onExportError(final String msg) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    toast(msg);
                }
            });
        }
    }
    }
