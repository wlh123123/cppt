import{d as s,f as v,v as f,j as r,p as i,q as h}from"./index-GDBH9v25.js";/**
 * tdesign v1.17.2
 * (c) 2025 tdesign
 * @license MIT
 */var p={align:{type:String,default:"center",validator:function(t){return t?["left","right","center"].includes(t):!0}},content:{type:[String,Function]},dashed:Boolean,default:{type:[String,Function]},layout:{type:String,default:"horizontal",validator:function(t){return t?["horizontal","vertical"].includes(t):!0}},theme:{type:String,validator:function(t){return t?["horizontal","vertical"].includes(t):!0}}};/**
 * tdesign v1.17.2
 * (c) 2025 tdesign
 * @license MIT
 */var g=s({name:"TDivider",props:p,setup:function(t){var e=v("divider"),o=f();return function(){var u=t.layout,c=t.dashed,l=t.align,a=o("default","content"),d=["".concat(e.value),["".concat(e.value,"--").concat(u)],r(r(r({},"".concat(e.value,"--dashed"),!!c),"".concat(e.value,"--with-text"),!!a),"".concat(e.value,"--with-text-").concat(l),!!a)];return i("div",{class:d},[a&&i("span",{class:"".concat(e.value,"__inner-text")},[a])])}}});/**
 * tdesign v1.17.2
 * (c) 2025 tdesign
 * @license MIT
 */var m=h(g);export{m as D};
