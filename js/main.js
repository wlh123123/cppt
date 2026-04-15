var QRCode;!function(){function a(a){this.mode=c.MODE_8BIT_BYTE,this.data=a,this.parsedData=[];for(var b=[],d=0,e=this.data.length;e>d;d++){var f=this.data.charCodeAt(d);f>65536?(b[0]=240|(1835008&f)>>>18,b[1]=128|(258048&f)>>>12,b[2]=128|(4032&f)>>>6,b[3]=128|63&f):f>2048?(b[0]=224|(61440&f)>>>12,b[1]=128|(4032&f)>>>6,b[2]=128|63&f):f>128?(b[0]=192|(1984&f)>>>6,b[1]=128|63&f):b[0]=f,this.parsedData=this.parsedData.concat(b)}this.parsedData.length!=this.data.length&&(this.parsedData.unshift(191),this.parsedData.unshift(187),this.parsedData.unshift(239))}function b(a,b){this.typeNumber=a,this.errorCorrectLevel=b,this.modules=null,this.moduleCount=0,this.dataCache=null,this.dataList=[]}function i(a,b){if(void 0==a.length)throw new Error(a.length+"/"+b);for(var c=0;c<a.length&&0==a[c];)c++;this.num=new Array(a.length-c+b);for(var d=0;d<a.length-c;d++)this.num[d]=a[d+c]}function j(a,b){this.totalCount=a,this.dataCount=b}function k(){this.buffer=[],this.length=0}function m(){return"undefined"!=typeof CanvasRenderingContext2D}function n(){var a=!1,b=navigator.userAgent;return/android/i.test(b)&&(a=!0,aMat=b.toString().match(/android ([0-9]\.[0-9])/i),aMat&&aMat[1]&&(a=parseFloat(aMat[1]))),a}function r(a,b){for(var c=1,e=s(a),f=0,g=l.length;g>=f;f++){var h=0;switch(b){case d.L:h=l[f][0];break;case d.M:h=l[f][1];break;case d.Q:h=l[f][2];break;case d.H:h=l[f][3]}if(h>=e)break;c++}if(c>l.length)throw new Error("Too long data");return c}function s(a){var b=encodeURI(a).toString().replace(/\%[0-9a-fA-F]{2}/g,"a");return b.length+(b.length!=a?3:0)}a.prototype={getLength:function(){return this.parsedData.length},write:function(a){for(var b=0,c=this.parsedData.length;c>b;b++)a.put(this.parsedData[b],8)}},b.prototype={addData:function(b){var c=new a(b);this.dataList.push(c),this.dataCache=null},isDark:function(a,b){if(0>a||this.moduleCount<=a||0>b||this.moduleCount<=b)throw new Error(a+","+b);return this.modules[a][b]},getModuleCount:function(){return this.moduleCount},make:function(){this.makeImpl(!1,this.getBestMaskPattern())},makeImpl:function(a,c){this.moduleCount=4*this.typeNumber+17,this.modules=new Array(this.moduleCount);for(var d=0;d<this.moduleCount;d++){this.modules[d]=new Array(this.moduleCount);for(var e=0;e<this.moduleCount;e++)this.modules[d][e]=null}this.setupPositionProbePattern(0,0),this.setupPositionProbePattern(this.moduleCount-7,0),this.setupPositionProbePattern(0,this.moduleCount-7),this.setupPositionAdjustPattern(),this.setupTimingPattern(),this.setupTypeInfo(a,c),this.typeNumber>=7&&this.setupTypeNumber(a),null==this.dataCache&&(this.dataCache=b.createData(this.typeNumber,this.errorCorrectLevel,this.dataList)),this.mapData(this.dataCache,c)},setupPositionProbePattern:function(a,b){for(var c=-1;7>=c;c++)if(!(-1>=a+c||this.moduleCount<=a+c))for(var d=-1;7>=d;d++)-1>=b+d||this.moduleCount<=b+d||(this.modules[a+c][b+d]=c>=0&&6>=c&&(0==d||6==d)||d>=0&&6>=d&&(0==c||6==c)||c>=2&&4>=c&&d>=2&&4>=d?!0:!1)},getBestMaskPattern:function(){for(var a=0,b=0,c=0;8>c;c++){this.makeImpl(!0,c);var d=f.getLostPoint(this);(0==c||a>d)&&(a=d,b=c)}return b},createMovieClip:function(a,b,c){var d=a.createEmptyMovieClip(b,c),e=1;this.make();for(var f=0;f<this.modules.length;f++)for(var g=f*e,h=0;h<this.modules[f].length;h++){var i=h*e,j=this.modules[f][h];j&&(d.beginFill(0,100),d.moveTo(i,g),d.lineTo(i+e,g),d.lineTo(i+e,g+e),d.lineTo(i,g+e),d.endFill())}return d},setupTimingPattern:function(){for(var a=8;a<this.moduleCount-8;a++)null==this.modules[a][6]&&(this.modules[a][6]=0==a%2);for(var b=8;b<this.moduleCount-8;b++)null==this.modules[6][b]&&(this.modules[6][b]=0==b%2)},setupPositionAdjustPattern:function(){for(var a=f.getPatternPosition(this.typeNumber),b=0;b<a.length;b++)for(var c=0;c<a.length;c++){var d=a[b],e=a[c];if(null==this.modules[d][e])for(var g=-2;2>=g;g++)for(var h=-2;2>=h;h++)this.modules[d+g][e+h]=-2==g||2==g||-2==h||2==h||0==g&&0==h?!0:!1}},setupTypeNumber:function(a){for(var b=f.getBCHTypeNumber(this.typeNumber),c=0;18>c;c++){var d=!a&&1==(1&b>>c);this.modules[Math.floor(c/3)][c%3+this.moduleCount-8-3]=d}for(var c=0;18>c;c++){var d=!a&&1==(1&b>>c);this.modules[c%3+this.moduleCount-8-3][Math.floor(c/3)]=d}},setupTypeInfo:function(a,b){for(var c=this.errorCorrectLevel<<3|b,d=f.getBCHTypeInfo(c),e=0;15>e;e++){var g=!a&&1==(1&d>>e);6>e?this.modules[e][8]=g:8>e?this.modules[e+1][8]=g:this.modules[this.moduleCount-15+e][8]=g}for(var e=0;15>e;e++){var g=!a&&1==(1&d>>e);8>e?this.modules[8][this.moduleCount-e-1]=g:9>e?this.modules[8][15-e-1+1]=g:this.modules[8][15-e-1]=g}this.modules[this.moduleCount-8][8]=!a},mapData:function(a,b){for(var c=-1,d=this.moduleCount-1,e=7,g=0,h=this.moduleCount-1;h>0;h-=2)for(6==h&&h--;;){for(var i=0;2>i;i++)if(null==this.modules[d][h-i]){var j=!1;g<a.length&&(j=1==(1&a[g]>>>e));var k=f.getMask(b,d,h-i);k&&(j=!j),this.modules[d][h-i]=j,e--,-1==e&&(g++,e=7)}if(d+=c,0>d||this.moduleCount<=d){d-=c,c=-c;break}}}},b.PAD0=236,b.PAD1=17,b.createData=function(a,c,d){for(var e=j.getRSBlocks(a,c),g=new k,h=0;h<d.length;h++){var i=d[h];g.put(i.mode,4),g.put(i.getLength(),f.getLengthInBits(i.mode,a)),i.write(g)}for(var l=0,h=0;h<e.length;h++)l+=e[h].dataCount;if(g.getLengthInBits()>8*l)throw new Error("code length overflow. ("+g.getLengthInBits()+">"+8*l+")");for(g.getLengthInBits()+4<=8*l&&g.put(0,4);0!=g.getLengthInBits()%8;)g.putBit(!1);for(;;){if(g.getLengthInBits()>=8*l)break;if(g.put(b.PAD0,8),g.getLengthInBits()>=8*l)break;g.put(b.PAD1,8)}return b.createBytes(g,e)},b.createBytes=function(a,b){for(var c=0,d=0,e=0,g=new Array(b.length),h=new Array(b.length),j=0;j<b.length;j++){var k=b[j].dataCount,l=b[j].totalCount-k;d=Math.max(d,k),e=Math.max(e,l),g[j]=new Array(k);for(var m=0;m<g[j].length;m++)g[j][m]=255&a.buffer[m+c];c+=k;var n=f.getErrorCorrectPolynomial(l),o=new i(g[j],n.getLength()-1),p=o.mod(n);h[j]=new Array(n.getLength()-1);for(var m=0;m<h[j].length;m++){var q=m+p.getLength()-h[j].length;h[j][m]=q>=0?p.get(q):0}}for(var r=0,m=0;m<b.length;m++)r+=b[m].totalCount;for(var s=new Array(r),t=0,m=0;d>m;m++)for(var j=0;j<b.length;j++)m<g[j].length&&(s[t++]=g[j][m]);for(var m=0;e>m;m++)for(var j=0;j<b.length;j++)m<h[j].length&&(s[t++]=h[j][m]);return s};for(var c={MODE_NUMBER:1,MODE_ALPHA_NUM:2,MODE_8BIT_BYTE:4,MODE_KANJI:8},d={L:1,M:0,Q:3,H:2},e={PATTERN000:0,PATTERN001:1,PATTERN010:2,PATTERN011:3,PATTERN100:4,PATTERN101:5,PATTERN110:6,PATTERN111:7},f={PATTERN_POSITION_TABLE:[[],[6,18],[6,22],[6,26],[6,30],[6,34],[6,22,38],[6,24,42],[6,26,46],[6,28,50],[6,30,54],[6,32,58],[6,34,62],[6,26,46,66],[6,26,48,70],[6,26,50,74],[6,30,54,78],[6,30,56,82],[6,30,58,86],[6,34,62,90],[6,28,50,72,94],[6,26,50,74,98],[6,30,54,78,102],[6,28,54,80,106],[6,32,58,84,110],[6,30,58,86,114],[6,34,62,90,118],[6,26,50,74,98,122],[6,30,54,78,102,126],[6,26,52,78,104,130],[6,30,56,82,108,134],[6,34,60,86,112,138],[6,30,58,86,114,142],[6,34,62,90,118,146],[6,30,54,78,102,126,150],[6,24,50,76,102,128,154],[6,28,54,80,106,132,158],[6,32,58,84,110,136,162],[6,26,54,82,110,138,166],[6,30,58,86,114,142,170]],G15:1335,G18:7973,G15_MASK:21522,getBCHTypeInfo:function(a){for(var b=a<<10;f.getBCHDigit(b)-f.getBCHDigit(f.G15)>=0;)b^=f.G15<<f.getBCHDigit(b)-f.getBCHDigit(f.G15);return(a<<10|b)^f.G15_MASK},getBCHTypeNumber:function(a){for(var b=a<<12;f.getBCHDigit(b)-f.getBCHDigit(f.G18)>=0;)b^=f.G18<<f.getBCHDigit(b)-f.getBCHDigit(f.G18);return a<<12|b},getBCHDigit:function(a){for(var b=0;0!=a;)b++,a>>>=1;return b},getPatternPosition:function(a){return f.PATTERN_POSITION_TABLE[a-1]},getMask:function(a,b,c){switch(a){case e.PATTERN000:return 0==(b+c)%2;case e.PATTERN001:return 0==b%2;case e.PATTERN010:return 0==c%3;case e.PATTERN011:return 0==(b+c)%3;case e.PATTERN100:return 0==(Math.floor(b/2)+Math.floor(c/3))%2;case e.PATTERN101:return 0==b*c%2+b*c%3;case e.PATTERN110:return 0==(b*c%2+b*c%3)%2;case e.PATTERN111:return 0==(b*c%3+(b+c)%2)%2;default:throw new Error("bad maskPattern:"+a)}},getErrorCorrectPolynomial:function(a){for(var b=new i([1],0),c=0;a>c;c++)b=b.multiply(new i([1,g.gexp(c)],0));return b},getLengthInBits:function(a,b){if(b>=1&&10>b)switch(a){case c.MODE_NUMBER:return 10;case c.MODE_ALPHA_NUM:return 9;case c.MODE_8BIT_BYTE:return 8;case c.MODE_KANJI:return 8;default:throw new Error("mode:"+a)}else if(27>b)switch(a){case c.MODE_NUMBER:return 12;case c.MODE_ALPHA_NUM:return 11;case c.MODE_8BIT_BYTE:return 16;case c.MODE_KANJI:return 10;default:throw new Error("mode:"+a)}else{if(!(41>b))throw new Error("type:"+b);switch(a){case c.MODE_NUMBER:return 14;case c.MODE_ALPHA_NUM:return 13;case c.MODE_8BIT_BYTE:return 16;case c.MODE_KANJI:return 12;default:throw new Error("mode:"+a)}}},getLostPoint:function(a){for(var b=a.getModuleCount(),c=0,d=0;b>d;d++)for(var e=0;b>e;e++){for(var f=0,g=a.isDark(d,e),h=-1;1>=h;h++)if(!(0>d+h||d+h>=b))for(var i=-1;1>=i;i++)0>e+i||e+i>=b||(0!=h||0!=i)&&g==a.isDark(d+h,e+i)&&f++;f>5&&(c+=3+f-5)}for(var d=0;b-1>d;d++)for(var e=0;b-1>e;e++){var j=0;a.isDark(d,e)&&j++,a.isDark(d+1,e)&&j++,a.isDark(d,e+1)&&j++,a.isDark(d+1,e+1)&&j++,(0==j||4==j)&&(c+=3)}for(var d=0;b>d;d++)for(var e=0;b-6>e;e++)a.isDark(d,e)&&!a.isDark(d,e+1)&&a.isDark(d,e+2)&&a.isDark(d,e+3)&&a.isDark(d,e+4)&&!a.isDark(d,e+5)&&a.isDark(d,e+6)&&(c+=40);for(var e=0;b>e;e++)for(var d=0;b-6>d;d++)a.isDark(d,e)&&!a.isDark(d+1,e)&&a.isDark(d+2,e)&&a.isDark(d+3,e)&&a.isDark(d+4,e)&&!a.isDark(d+5,e)&&a.isDark(d+6,e)&&(c+=40);for(var k=0,e=0;b>e;e++)for(var d=0;b>d;d++)a.isDark(d,e)&&k++;var l=Math.abs(100*k/b/b-50)/5;return c+=10*l}},g={glog:function(a){if(1>a)throw new Error("glog("+a+")");return g.LOG_TABLE[a]},gexp:function(a){for(;0>a;)a+=255;for(;a>=256;)a-=255;return g.EXP_TABLE[a]},EXP_TABLE:new Array(256),LOG_TABLE:new Array(256)},h=0;8>h;h++)g.EXP_TABLE[h]=1<<h;for(var h=8;256>h;h++)g.EXP_TABLE[h]=g.EXP_TABLE[h-4]^g.EXP_TABLE[h-5]^g.EXP_TABLE[h-6]^g.EXP_TABLE[h-8];for(var h=0;255>h;h++)g.LOG_TABLE[g.EXP_TABLE[h]]=h;i.prototype={get:function(a){return this.num[a]},getLength:function(){return this.num.length},multiply:function(a){for(var b=new Array(this.getLength()+a.getLength()-1),c=0;c<this.getLength();c++)for(var d=0;d<a.getLength();d++)b[c+d]^=g.gexp(g.glog(this.get(c))+g.glog(a.get(d)));return new i(b,0)},mod:function(a){if(this.getLength()-a.getLength()<0)return this;for(var b=g.glog(this.get(0))-g.glog(a.get(0)),c=new Array(this.getLength()),d=0;d<this.getLength();d++)c[d]=this.get(d);for(var d=0;d<a.getLength();d++)c[d]^=g.gexp(g.glog(a.get(d))+b);return new i(c,0).mod(a)}},j.RS_BLOCK_TABLE=[[1,26,19],[1,26,16],[1,26,13],[1,26,9],[1,44,34],[1,44,28],[1,44,22],[1,44,16],[1,70,55],[1,70,44],[2,35,17],[2,35,13],[1,100,80],[2,50,32],[2,50,24],[4,25,9],[1,134,108],[2,67,43],[2,33,15,2,34,16],[2,33,11,2,34,12],[2,86,68],[4,43,27],[4,43,19],[4,43,15],[2,98,78],[4,49,31],[2,32,14,4,33,15],[4,39,13,1,40,14],[2,121,97],[2,60,38,2,61,39],[4,40,18,2,41,19],[4,40,14,2,41,15],[2,146,116],[3,58,36,2,59,37],[4,36,16,4,37,17],[4,36,12,4,37,13],[2,86,68,2,87,69],[4,69,43,1,70,44],[6,43,19,2,44,20],[6,43,15,2,44,16],[4,101,81],[1,80,50,4,81,51],[4,50,22,4,51,23],[3,36,12,8,37,13],[2,116,92,2,117,93],[6,58,36,2,59,37],[4,46,20,6,47,21],[7,42,14,4,43,15],[4,133,107],[8,59,37,1,60,38],[8,44,20,4,45,21],[12,33,11,4,34,12],[3,145,115,1,146,116],[4,64,40,5,65,41],[11,36,16,5,37,17],[11,36,12,5,37,13],[5,109,87,1,110,88],[5,65,41,5,66,42],[5,54,24,7,55,25],[11,36,12],[5,122,98,1,123,99],[7,73,45,3,74,46],[15,43,19,2,44,20],[3,45,15,13,46,16],[1,135,107,5,136,108],[10,74,46,1,75,47],[1,50,22,15,51,23],[2,42,14,17,43,15],[5,150,120,1,151,121],[9,69,43,4,70,44],[17,50,22,1,51,23],[2,42,14,19,43,15],[3,141,113,4,142,114],[3,70,44,11,71,45],[17,47,21,4,48,22],[9,39,13,16,40,14],[3,135,107,5,136,108],[3,67,41,13,68,42],[15,54,24,5,55,25],[15,43,15,10,44,16],[4,144,116,4,145,117],[17,68,42],[17,50,22,6,51,23],[19,46,16,6,47,17],[2,139,111,7,140,112],[17,74,46],[7,54,24,16,55,25],[34,37,13],[4,151,121,5,152,122],[4,75,47,14,76,48],[11,54,24,14,55,25],[16,45,15,14,46,16],[6,147,117,4,148,118],[6,73,45,14,74,46],[11,54,24,16,55,25],[30,46,16,2,47,17],[8,132,106,4,133,107],[8,75,47,13,76,48],[7,54,24,22,55,25],[22,45,15,13,46,16],[10,142,114,2,143,115],[19,74,46,4,75,47],[28,50,22,6,51,23],[33,46,16,4,47,17],[8,152,122,4,153,123],[22,73,45,3,74,46],[8,53,23,26,54,24],[12,45,15,28,46,16],[3,147,117,10,148,118],[3,73,45,23,74,46],[4,54,24,31,55,25],[11,45,15,31,46,16],[7,146,116,7,147,117],[21,73,45,7,74,46],[1,53,23,37,54,24],[19,45,15,26,46,16],[5,145,115,10,146,116],[19,75,47,10,76,48],[15,54,24,25,55,25],[23,45,15,25,46,16],[13,145,115,3,146,116],[2,74,46,29,75,47],[42,54,24,1,55,25],[23,45,15,28,46,16],[17,145,115],[10,74,46,23,75,47],[10,54,24,35,55,25],[19,45,15,35,46,16],[17,145,115,1,146,116],[14,74,46,21,75,47],[29,54,24,19,55,25],[11,45,15,46,46,16],[13,145,115,6,146,116],[14,74,46,23,75,47],[44,54,24,7,55,25],[59,46,16,1,47,17],[12,151,121,7,152,122],[12,75,47,26,76,48],[39,54,24,14,55,25],[22,45,15,41,46,16],[6,151,121,14,152,122],[6,75,47,34,76,48],[46,54,24,10,55,25],[2,45,15,64,46,16],[17,152,122,4,153,123],[29,74,46,14,75,47],[49,54,24,10,55,25],[24,45,15,46,46,16],[4,152,122,18,153,123],[13,74,46,32,75,47],[48,54,24,14,55,25],[42,45,15,32,46,16],[20,147,117,4,148,118],[40,75,47,7,76,48],[43,54,24,22,55,25],[10,45,15,67,46,16],[19,148,118,6,149,119],[18,75,47,31,76,48],[34,54,24,34,55,25],[20,45,15,61,46,16]],j.getRSBlocks=function(a,b){var c=j.getRsBlockTable(a,b);if(void 0==c)throw new Error("bad rs block @ typeNumber:"+a+"/errorCorrectLevel:"+b);for(var d=c.length/3,e=[],f=0;d>f;f++)for(var g=c[3*f+0],h=c[3*f+1],i=c[3*f+2],k=0;g>k;k++)e.push(new j(h,i));return e},j.getRsBlockTable=function(a,b){switch(b){case d.L:return j.RS_BLOCK_TABLE[4*(a-1)+0];case d.M:return j.RS_BLOCK_TABLE[4*(a-1)+1];case d.Q:return j.RS_BLOCK_TABLE[4*(a-1)+2];case d.H:return j.RS_BLOCK_TABLE[4*(a-1)+3];default:return void 0}},k.prototype={get:function(a){var b=Math.floor(a/8);return 1==(1&this.buffer[b]>>>7-a%8)},put:function(a,b){for(var c=0;b>c;c++)this.putBit(1==(1&a>>>b-c-1))},getLengthInBits:function(){return this.length},putBit:function(a){var b=Math.floor(this.length/8);this.buffer.length<=b&&this.buffer.push(0),a&&(this.buffer[b]|=128>>>this.length%8),this.length++}};var l=[[17,14,11,7],[32,26,20,14],[53,42,32,24],[78,62,46,34],[106,84,60,44],[134,106,74,58],[154,122,86,64],[192,152,108,84],[230,180,130,98],[271,213,151,119],[321,251,177,137],[367,287,203,155],[425,331,241,177],[458,362,258,194],[520,412,292,220],[586,450,322,250],[644,504,364,280],[718,560,394,310],[792,624,442,338],[858,666,482,382],[929,711,509,403],[1003,779,565,439],[1091,857,611,461],[1171,911,661,511],[1273,997,715,535],[1367,1059,751,593],[1465,1125,805,625],[1528,1190,868,658],[1628,1264,908,698],[1732,1370,982,742],[1840,1452,1030,790],[1952,1538,1112,842],[2068,1628,1168,898],[2188,1722,1228,958],[2303,1809,1283,983],[2431,1911,1351,1051],[2563,1989,1423,1093],[2699,2099,1499,1139],[2809,2213,1579,1219],[2953,2331,1663,1273]],o=function(){var a=function(a,b){this._el=a,this._htOption=b};return a.prototype.draw=function(a){function g(a,b){var c=document.createElementNS("http://www.w3.org/2000/svg",a);for(var d in b)b.hasOwnProperty(d)&&c.setAttribute(d,b[d]);return c}var b=this._htOption,c=this._el,d=a.getModuleCount();Math.floor(b.width/d),Math.floor(b.height/d),this.clear();var h=g("svg",{viewBox:"0 0 "+String(d)+" "+String(d),width:"100%",height:"100%",fill:b.colorLight});h.setAttributeNS("http://www.w3.org/2000/xmlns/","xmlns:xlink","http://www.w3.org/1999/xlink"),c.appendChild(h),h.appendChild(g("rect",{fill:b.colorDark,width:"1",height:"1",id:"template"}));for(var i=0;d>i;i++)for(var j=0;d>j;j++)if(a.isDark(i,j)){var k=g("use",{x:String(i),y:String(j)});k.setAttributeNS("http://www.w3.org/1999/xlink","href","#template"),h.appendChild(k)}},a.prototype.clear=function(){for(;this._el.hasChildNodes();)this._el.removeChild(this._el.lastChild)},a}(),p="svg"===document.documentElement.tagName.toLowerCase(),q=p?o:m()?function(){function a(){this._elImage.src=this._elCanvas.toDataURL("image/png"),this._elImage.style.display="block",this._elCanvas.style.display="none"}function d(a,b){var c=this;if(c._fFail=b,c._fSuccess=a,null===c._bSupportDataURI){var d=document.createElement("img"),e=function(){c._bSupportDataURI=!1,c._fFail&&_fFail.call(c)},f=function(){c._bSupportDataURI=!0,c._fSuccess&&c._fSuccess.call(c)};return d.onabort=e,d.onerror=e,d.onload=f,d.src="data:image/gif;base64,iVBORw0KGgoAAAANSUhEUgAAAAUAAAAFCAYAAACNbyblAAAAHElEQVQI12P4//8/w38GIAXDIBKE0DHxgljNBAAO9TXL0Y4OHwAAAABJRU5ErkJggg==",void 0}c._bSupportDataURI===!0&&c._fSuccess?c._fSuccess.call(c):c._bSupportDataURI===!1&&c._fFail&&c._fFail.call(c)}if(this._android&&this._android<=2.1){var b=1/window.devicePixelRatio,c=CanvasRenderingContext2D.prototype.drawImage;CanvasRenderingContext2D.prototype.drawImage=function(a,d,e,f,g,h,i,j){if("nodeName"in a&&/img/i.test(a.nodeName))for(var l=arguments.length-1;l>=1;l--)arguments[l]=arguments[l]*b;else"undefined"==typeof j&&(arguments[1]*=b,arguments[2]*=b,arguments[3]*=b,arguments[4]*=b);c.apply(this,arguments)}}var e=function(a,b){this._bIsPainted=!1,this._android=n(),this._htOption=b,this._elCanvas=document.createElement("canvas"),this._elCanvas.width=b.width,this._elCanvas.height=b.height,a.appendChild(this._elCanvas),this._el=a,this._oContext=this._elCanvas.getContext("2d"),this._bIsPainted=!1,this._elImage=document.createElement("img"),this._elImage.style.display="none",this._el.appendChild(this._elImage),this._bSupportDataURI=null};return e.prototype.draw=function(a){var b=this._elImage,c=this._oContext,d=this._htOption,e=a.getModuleCount(),f=d.width/e,g=d.height/e,h=Math.round(f),i=Math.round(g);b.style.display="none",this.clear();for(var j=0;e>j;j++)for(var k=0;e>k;k++){var l=a.isDark(j,k),m=k*f,n=j*g;c.strokeStyle=l?d.colorDark:d.colorLight,c.lineWidth=1,c.fillStyle=l?d.colorDark:d.colorLight,c.fillRect(m,n,f,g),c.strokeRect(Math.floor(m)+.5,Math.floor(n)+.5,h,i),c.strokeRect(Math.ceil(m)-.5,Math.ceil(n)-.5,h,i)}this._bIsPainted=!0},e.prototype.makeImage=function(){this._bIsPainted&&d.call(this,a)},e.prototype.isPainted=function(){return this._bIsPainted},e.prototype.clear=function(){this._oContext.clearRect(0,0,this._elCanvas.width,this._elCanvas.height),this._bIsPainted=!1},e.prototype.round=function(a){return a?Math.floor(1e3*a)/1e3:a},e}():function(){var a=function(a,b){this._el=a,this._htOption=b};return a.prototype.draw=function(a){for(var b=this._htOption,c=this._el,d=a.getModuleCount(),e=Math.floor(b.width/d),f=Math.floor(b.height/d),g=['<table style="border:0;border-collapse:collapse;">'],h=0;d>h;h++){g.push("<tr>");for(var i=0;d>i;i++)g.push('<td style="border:0;border-collapse:collapse;padding:0;margin:0;width:'+e+"px;height:"+f+"px;background-color:"+(a.isDark(h,i)?b.colorDark:b.colorLight)+';"></td>');g.push("</tr>")}g.push("</table>"),c.innerHTML=g.join("");var j=c.childNodes[0],k=(b.width-j.offsetWidth)/2,l=(b.height-j.offsetHeight)/2;k>0&&l>0&&(j.style.margin=l+"px "+k+"px")},a.prototype.clear=function(){this._el.innerHTML=""},a}();QRCode=function(a,b){if(this._htOption={width:256,height:256,typeNumber:4,colorDark:"#000000",colorLight:"#ffffff",correctLevel:d.H},"string"==typeof b&&(b={text:b}),b)for(var c in b)this._htOption[c]=b[c];"string"==typeof a&&(a=document.getElementById(a)),this._android=n(),this._el=a,this._oQRCode=null,this._oDrawing=new q(this._el,this._htOption),this._htOption.text&&this.makeCode(this._htOption.text)},QRCode.prototype.makeCode=function(a){this._oQRCode=new b(r(a,this._htOption.correctLevel),this._htOption.correctLevel),this._oQRCode.addData(a),this._oQRCode.make(),this._el.title=a,this._oDrawing.draw(this._oQRCode),this.makeImage()},QRCode.prototype.makeImage=function(){"function"==typeof this._oDrawing.makeImage&&(!this._android||this._android>=3)&&this._oDrawing.makeImage()},QRCode.prototype.clear=function(){this._oDrawing.clear()},QRCode.CorrectLevel=d}();

document.addEventListener('DOMContentLoaded', () => {
    // Initialize Sidebar Renderer
    const sidebar = new SidebarRenderer(sidebarData, {
        mainNav: 'main-nav',
        subMenu: 'sub-menu-list',
        subHeader: 'sub-sidebar-header'
    });
    
    sidebar.init();
    try {
        const tv = String(sessionStorage.getItem('tokenValue') || '').trim();
        if (!tv) {
            const url = `login.html?returnUrl=${encodeURIComponent(location.href)}`;
            window.location.replace(url);
            return;
        }
    } catch {
    }
    if (String(location.hash || '') === '#report-center') {
        window.dispatchEvent(new CustomEvent('subModuleChanged', { detail: { subModuleId: 'report-library' } }));
        const contentBody = document.getElementById('content-body');
        if (contentBody) contentBody.scrollTop = 0;
        const iframe = document.getElementById('report-center-iframe');
        const scrollIframeTop = () => {
            try {
                iframe?.contentWindow?.scrollTo?.(0, 0);
            } catch {
            }
        };
        if (iframe) iframe.addEventListener('load', scrollIframeTop, { once: true });
        scrollIframeTop();
    }

    const roleTrigger = document.getElementById('role-switch-trigger');
    const roleMenu = document.getElementById('role-switch-menu');
    if (roleTrigger && roleMenu) {
        const getRole = () => {
            try {
                return sessionStorage.getItem('userRole') || 'admin';
            } catch {
                return 'admin';
            }
        };

        const setRole = (role) => {
            try {
                sessionStorage.setItem('userRole', role);
            } catch {
            }
        };

        const renderRoleActive = () => {
            const role = getRole();
            roleMenu.querySelectorAll('[data-role]').forEach(btn => {
                btn.classList.toggle('active', btn.getAttribute('data-role') === role);
            });
        };

        const openMenu = () => {
            renderRoleActive();
            roleMenu.classList.remove('hidden');
        };

        const closeMenu = () => {
            roleMenu.classList.add('hidden');
        };

        roleTrigger.addEventListener('click', (e) => {
            e.stopPropagation();
            if (roleMenu.classList.contains('hidden')) openMenu();
            else closeMenu();
        });

        roleTrigger.addEventListener('keydown', (e) => {
            if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault();
                if (roleMenu.classList.contains('hidden')) openMenu();
                else closeMenu();
            }
            if (e.key === 'Escape') closeMenu();
        });

        roleMenu.addEventListener('click', (e) => {
            e.stopPropagation();
            const btn = e.target.closest?.('[data-role]');
            if (!btn) return;
            const role = btn.getAttribute('data-role') || 'admin';
            try {
                sessionStorage.removeItem('tokenValue');
                sessionStorage.removeItem('tokenName');
                sessionStorage.removeItem('userId');
                sessionStorage.removeItem('username');
                sessionStorage.removeItem('displayName');
                sessionStorage.removeItem('graderId');
            } catch { }
            setRole(role === 'student' ? 'student' : 'admin');
            const ret = role === 'student' ? 'microcourse-home.html' : 'index.html';
            window.location.href = `login.html?returnUrl=${encodeURIComponent(ret)}`;
        });

        document.addEventListener('click', () => closeMenu());
        window.addEventListener('keydown', (e) => {
            if (e.key === 'Escape') closeMenu();
        });
    }

    window.addEventListener('moduleChanged', (e) => {
        const moduleId = e.detail.moduleId;
        if (moduleId !== 'job-model' && moduleId !== 'personality-model') return;

        document.querySelectorAll('.module-view').forEach(el => el.classList.add('hidden'));
        if (moduleId === 'job-model') {
            document.getElementById('view-model-management').classList.remove('hidden');
        }
        if (moduleId === 'personality-model') {
            document.getElementById('view-personality-model').classList.remove('hidden');
        }
    });

    // Listen for module changes to update content view (Mock implementation)
    window.addEventListener('subModuleChanged', (e) => {
        const subId = e.detail.subModuleId;
        console.log('Sub-module changed to:', subId);
        
        // Hide all views first
        document.querySelectorAll('.module-view').forEach(el => el.classList.add('hidden'));
        
        if (subId === 'job-model-mgmt' || subId === 'model-mgmt') {
            document.getElementById('view-model-management').classList.remove('hidden');
        } else if (subId === 'assessment-mgmt') {
            document.getElementById('view-assessment-management').classList.remove('hidden');
        } else if (subId === 'marking-tasks') {
            document.getElementById('view-teacher-marking').classList.remove('hidden');
        } else if (subId === 'homework-library') {
            document.getElementById('view-homework-library')?.classList.remove('hidden');
            window.HomeworkLibraryManager?.init?.();
        } else if (subId === 'report-library' || subId === 'report-templates') {
            document.getElementById('view-report-center').classList.remove('hidden');
            const iframe = document.getElementById('report-center-iframe');
            const target = subId === 'report-templates' ? 'report-templates.html' : 'report-reports.html';
            if (iframe && iframe.getAttribute('src') !== target) iframe.setAttribute('src', target);
        } else if (subId === 'personality-model') { 
             // Note: Assuming 'personality-model' ID exists in sidebar-data
             // But based on current data structure, it might be a different ID or need adding
             document.getElementById('view-personality-model').classList.remove('hidden');
        } else if (subId === 'question-bank') {
             document.getElementById('view-question-bank').classList.remove('hidden');
             if (window.QuestionBankManager) {
                 window.QuestionBankManager.init();
             }
        } else if (subId === 'paper-mgmt') {
             document.getElementById('view-paper-management').classList.remove('hidden');
        } else {
             // Default fallback or show "Not Implemented"
             console.warn('View not implemented for', subId);
        }
    });

    // Special handling for Personality Model if it's a separate menu item
    // Let's check sidebar-data structure. If Personality is part of Model Management (which it isn't in the provided data), we need to adjust.
    // The prompt says "Personality Model Configuration (Interface Integration)" is part of "Model Management Center".
    // In sidebar-data.js, we have:
    // subModules: [
    //     { id: 'model-mgmt', label: '模型管理' },
    //     { id: 'question-bank', label: '题库管理' },
    //     { id: 'paper-mgmt', label: '组卷管理' }
    // ]
    // We should probably add '性格模型配置' to sidebar-data.js to access it.
    
    // Initialize Resizable Columns
    initResizableColumns();
    initPaperManagement();
    initAssessmentManagement();
    initTeacherMarking();
});

function initResizableColumns() {
    const table = document.querySelector('.resizable-table');
    if (!table) return;

    const cols = table.querySelectorAll('th');
    [].forEach.call(cols, function (col) {
        // Find resizer div
        const resizer = col.querySelector('.resizer');
        if (!resizer) return;

        createResizableColumn(col, resizer);
    });
}

function createResizableColumn(col, resizer) {
    let x = 0;
    let w = 0;

    const mouseDownHandler = function (e) {
        x = e.clientX;
        const styles = window.getComputedStyle(col);
        w = parseInt(styles.width, 10);

        document.addEventListener('mousemove', mouseMoveHandler);
        document.addEventListener('mouseup', mouseUpHandler);
        
        resizer.classList.add('resizing');
    };

    const mouseMoveHandler = function (e) {
        const dx = e.clientX - x;
        col.style.width = `${w + dx}px`;
    };

    const mouseUpHandler = function () {
        document.removeEventListener('mousemove', mouseMoveHandler);
        document.removeEventListener('mouseup', mouseUpHandler);
        
        resizer.classList.remove('resizing');
    };

    resizer.addEventListener('mousedown', mouseDownHandler);
}

function showToast(message) {
    const text = message == null ? '' : String(message);
    if (!text) return;
    let el = document.getElementById('app-toast');
    if (!el) {
        el = document.createElement('div');
        el.id = 'app-toast';
        el.className = 'app-toast';
        document.body.appendChild(el);
    }
    el.textContent = text;
    el.classList.add('show');
    const prev = el.getAttribute('data-timeout-id');
    if (prev) window.clearTimeout(Number(prev));
    const id = window.setTimeout(() => {
        el.classList.remove('show');
    }, 1800);
    el.setAttribute('data-timeout-id', String(id));
}

function initAssessmentManagement() {
    const view = document.getElementById('view-assessment-management');
    if (!view) return;

    const listPanel = document.getElementById('am-list-panel');
    const editorPanel = document.getElementById('am-editor-panel');
    const detailPanel = document.getElementById('am-detail-panel');
    const tableBody = document.getElementById('am-table-body');
    const statusFilter = document.getElementById('am-filter-status');
    const scoreFilter = document.getElementById('am-filter-score');
    const typeFilter = document.getElementById('am-filter-type');
    const requiredFilter = document.getElementById('am-filter-required');
    const searchInput = document.getElementById('am-search-input');
    const searchBtn = document.getElementById('am-search-btn');
    const resetBtn = document.getElementById('am-reset-btn');
    const createBtn = document.getElementById('am-create-btn');

    const detailTitle = document.getElementById('am-detail-title');
    const detailMeta = document.getElementById('am-detail-meta');
    const detailBack = document.getElementById('am-detail-back');
    const detailPublishScoreBtn = document.getElementById('am-detail-publish-score');
    const detailWithdrawScoreBtn = document.getElementById('am-detail-withdraw-score');
    const detailCloneBtn = document.getElementById('am-detail-clone');
    const detailPublishBtn = document.getElementById('am-detail-publish');
    const detailStartBtn = document.getElementById('am-detail-start');
    const detailEndBtn = document.getElementById('am-detail-end');
    const detailRemind = document.getElementById('am-detail-remind');
    const settingsPanel = document.getElementById('am-panel-settings');
    const settingsForm = document.getElementById('am-settings-form');
    const peopleBody = document.getElementById('am-people-body');
    const participantsPanel = document.getElementById('am-panel-participants');
    const peopleSelectAll = document.getElementById('am-people-select-all');
    const peopleFilterClass = document.getElementById('am-people-filter-class');
    const peopleFilterMajor = document.getElementById('am-people-filter-major');
    const peopleFilterStatus = document.getElementById('am-people-filter-status');
    const peopleSearchInput = document.getElementById('am-people-search-input');
    const peopleSearchBtn = document.getElementById('am-people-search-btn');
    const peopleResetBtn = document.getElementById('am-people-reset-btn');
    const addPeopleBtn = document.getElementById('am-add-people');
    const remindBatchBtn = document.getElementById('am-people-remind-batch');
    const exportBatchBtn = document.getElementById('am-people-export-batch');
    const markingDoneBtn = document.getElementById('am-marking-done');

    const scoreConfirmModal = document.getElementById('am-score-confirm-modal');
    const scoreConfirmTitle = document.getElementById('am-score-confirm-title');
    const scoreConfirmBody = document.getElementById('am-score-confirm-body');
    const scoreConfirmClose = document.getElementById('am-score-confirm-close');
    const scoreConfirmCancel = document.getElementById('am-score-confirm-cancel');
    const scoreConfirmOk = document.getElementById('am-score-confirm-ok');

    const editorTitle = document.getElementById('am-editor-title');
    const editorMeta = document.getElementById('am-editor-meta');
    const editorCancel = document.getElementById('am-editor-cancel');
    const editorPublish = document.getElementById('am-editor-publish');
    const editorForm = document.getElementById('am-edit-form');

    const editorPeopleModal = document.getElementById('am-editor-people-modal');
    const editorPeopleTree = document.getElementById('am-editor-people-tree');
    const editorPeopleSearch = document.getElementById('am-editor-people-search');
    const editorPeopleClose = document.getElementById('am-editor-people-close');
    const editorPeopleCancel = document.getElementById('am-editor-people-cancel');
    const editorPeopleConfirm = document.getElementById('am-editor-people-confirm');
    const editorPeopleSelectAll = document.getElementById('am-editor-people-select-all');
    const editorPeopleInvert = document.getElementById('am-editor-people-invert');
    const editorPeopleSelected = document.getElementById('am-editor-people-selected');
    const editorPeopleSelectedCount = document.getElementById('am-editor-people-selected-count');
    const editorPeopleRulePreview = document.getElementById('am-editor-people-rule-preview');

    const graderModal = document.getElementById('am-editor-grader-modal');
    const graderTree = document.getElementById('am-editor-grader-tree');
    const graderSearch = document.getElementById('am-editor-grader-search');
    const graderClose = document.getElementById('am-editor-grader-close');
    const graderCancel = document.getElementById('am-editor-grader-cancel');
    const graderConfirm = document.getElementById('am-editor-grader-confirm');
    const graderSelectAll = document.getElementById('am-editor-grader-select-all');
    const graderInvert = document.getElementById('am-editor-grader-invert');
    const graderSelected = document.getElementById('am-editor-grader-selected');

    const publishSuccessModal = document.getElementById('am-publish-success-modal');
    const publishSuccessClose = document.getElementById('am-publish-success-close');
    const publishSuccessOk = document.getElementById('am-publish-success-ok');
    const publishSuccessLink = document.getElementById('am-publish-success-link');
    const publishSuccessCopy = document.getElementById('am-publish-success-copy');
    const publishSuccessQr = document.getElementById('am-publish-success-qr');

    const linkModal = document.getElementById('am-link-modal');
    const linkClose = document.getElementById('am-link-close');
    const linkCancel = document.getElementById('am-link-cancel');
    const linkCopy = document.getElementById('am-link-copy');
    const linkInput = document.getElementById('am-link-input');

    const qrModal = document.getElementById('am-qr-modal');
    const qrClose = document.getElementById('am-qr-close');
    const qrCancel = document.getElementById('am-qr-cancel');
    const qrDownload = document.getElementById('am-qr-download');
    const qrBox = document.getElementById('am-qr-box');

    const addPeopleModal = document.getElementById('am-add-people-modal');
    const addPeopleBody = document.getElementById('am-add-people-body');
    const addPeopleClose = document.getElementById('am-add-people-close');
    const addPeopleCancel = document.getElementById('am-add-people-cancel');
    const addPeopleConfirm = document.getElementById('am-add-people-confirm');

    if (!listPanel || !editorPanel || !detailPanel || !tableBody || !statusFilter || !scoreFilter || !typeFilter || !requiredFilter || !searchInput || !resetBtn || !createBtn) return;
    if (!editorPublish || !editorCancel || !editorForm) return;
    if (!editorPeopleModal || !editorPeopleTree || !editorPeopleSearch || !editorPeopleClose || !editorPeopleCancel || !editorPeopleConfirm || !editorPeopleSelectAll || !editorPeopleInvert || !editorPeopleSelected) return;
    if (!graderModal || !graderTree || !graderSearch || !graderClose || !graderCancel || !graderConfirm || !graderSelectAll || !graderInvert || !graderSelected) return;
    if (!participantsPanel || !peopleBody || !peopleSelectAll || !peopleFilterClass || !peopleFilterMajor || !peopleFilterStatus || !peopleSearchInput || !peopleSearchBtn || !peopleResetBtn || !addPeopleBtn || !remindBatchBtn || !exportBatchBtn) return;
    if (!settingsPanel || !settingsForm) return;
    if (!linkModal || !linkClose || !linkCancel || !linkCopy || !linkInput) return;
    if (!qrModal || !qrClose || !qrCancel || !qrDownload || !qrBox) return;
    if (!scoreConfirmModal || !scoreConfirmTitle || !scoreConfirmBody || !scoreConfirmClose || !scoreConfirmCancel || !scoreConfirmOk) return;

    const pad2 = (n) => String(n).padStart(2, '0');
    const fmtNow = () => {
        const d = new Date();
        return `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())} ${pad2(d.getHours())}:${pad2(d.getMinutes())}`;
    };
    const fmtYmd = (d) => {
        try {
            const x = d instanceof Date ? d : new Date(d);
            if (Number.isNaN(x.getTime())) return '--';
            return `${x.getFullYear()}-${pad2(x.getMonth() + 1)}-${pad2(x.getDate())}`;
        } catch {
            return '--';
        }
    };

    const downloadTextFile = (filename, content, mime = 'text/plain;charset=utf-8') => {
        try {
            const blob = new Blob([content], { type: mime });
            const url = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = filename;
            document.body.appendChild(a);
            a.click();
            a.remove();
            URL.revokeObjectURL(url);
        } catch {
        }
    };
    const htmlEscape = (v) => String(v ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
    const downloadExcel = (filename, headers, rows) => {
        const safeName = String(filename || '导出').replace(/[\\/:*?"<>|]/g, '_');
        const th = (headers || []).map(h => `<th>${htmlEscape(h)}</th>`).join('');
        const trs = (rows || []).map(r => `<tr>${(r || []).map(c => `<td>${htmlEscape(c)}</td>`).join('')}</tr>`).join('');
        const html = `<!doctype html><html><head><meta charset="utf-8"></head><body><table border="1"><thead><tr>${th}</tr></thead><tbody>${trs}</tbody></table></body></html>`;
        downloadTextFile(safeName.endsWith('.xls') || safeName.endsWith('.xlsx') ? safeName : `${safeName}.xls`, html, 'application/vnd.ms-excel;charset=utf-8');
    };

    const API_BASE = (location.protocol === 'file:' || location.origin === 'null') ? 'http://localhost:8080' : '';
    const API_CREDENTIALS = API_BASE ? 'omit' : 'include';
    const downloadBackendFile = async (path, filename) => {
        // 需求文档 5.1.1.26：导出统计/导出名单等需要从后端直接下载二进制文件。
        const tokenName = String(sessionStorage.getItem('tokenName') || 'satoken').trim() || 'satoken';
        const tokenValue = String(sessionStorage.getItem('tokenValue') || '').trim();
        const headers = {};
        if (tokenValue) headers[tokenName] = tokenValue;
        const res = await fetch(`${API_BASE}${path}`, { method: 'GET', credentials: API_CREDENTIALS, headers });
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        const blob = await res.blob();
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = filename || 'download';
        document.body.appendChild(a);
        a.click();
        a.remove();
        URL.revokeObjectURL(url);
    };

    const runStatusLabel = (s) => {
        const map = {
            draft: '草稿',
            not_started: '未开始',
            in_progress: '进行中',
            ended: '已结束',
            marking: '批阅中'
        };
        return map[String(s || '')] || '未开始';
    };

    const scoreStatusLabel = (s) => {
        const map = { unpublished: '未发布', published: '已发布' };
        return map[String(s || '')] || '未发布';
    };

    const typeLabel = (t) => {
        const map = { job: '岗位技能测评', regular: '常规测评', personality: '性格测评' };
        return map[t] || '岗位技能测评';
    };

    const toast = (msg, type = 'info') => window.UiDialog?.toast?.(String(msg || ''), { type });

    const getPeopleUiStatus = (it, p) => {
        const needMarking = it?.needMarking === true;
        const s = String(p?.status || '');
        if (s === 'unfinished' || s === 'to_review' || s === 'done') return s;
        const reviewed = p?.reviewed === true || p?.marked === true || it?.markingCompleted === true;
        if (needMarking) {
            if (s === 'submitted' || s === 'to_mark') return reviewed ? 'done' : 'to_review';
            return 'unfinished';
        }
        if (s === 'submitted' || s === 'to_mark') return 'done';
        return 'unfinished';
    };

    const peopleStatusLabel = (uiStatus) => {
        const map = { unfinished: '未完成', to_review: '待批阅', done: '已完成' };
        return map[String(uiStatus || '')] || '未完成';
    };

    const loadReleaseState = () => {
        try {
            const raw = sessionStorage.getItem('mcAssessmentReleaseState');
            if (!raw) return {};
            const parsed = JSON.parse(raw);
            return parsed && typeof parsed === 'object' ? parsed : {};
        } catch {
            return {};
        }
    };
    const saveReleaseState = (state) => {
        try { sessionStorage.setItem('mcAssessmentReleaseState', JSON.stringify(state || {})); } catch { }
    };
    const setStudentRelease = (testType, testId, patch) => {
        const key = `${String(testType)}:${String(testId)}`;
        const state = loadReleaseState();
        const prev = state[key] || {};
        state[key] = { ...prev, ...(patch || {}) };
        saveReleaseState(state);
    };

    const canPublishScore = (it) => {
        if (!it) return false;
        if (String(it.scoreStatus || 'unpublished') === 'published') return false;
        const rs = String(it.runStatus || it.status || '');
        if (rs !== 'ended') return false;
        if (it.needMarking === true && it.markingCompleted !== true) return false;
        return true;
    };

    const syncLegacyStatus = (it) => {
        if (!it) return it;
        const scoreStatus = String(it.scoreStatus || 'unpublished');
        if (scoreStatus === 'published') {
            it.status = 'score_published';
            return it;
        }
        if (canPublishScore(it)) {
            it.status = 'can_publish';
            return it;
        }
        const rs = String(it.runStatus || it.status || 'not_started');
        it.status = rs;
        return it;
    };

    const normalizeAssessmentItem = (it) => {
        if (!it || typeof it !== 'object') return it;
        const legacy = String(it.status || '');
        let runStatus = String(it.runStatus || '');
        let scoreStatus = String(it.scoreStatus || '');

        if (!runStatus) {
            if (legacy === 'can_publish') runStatus = 'ended';
            else if (legacy === 'score_published') runStatus = 'ended';
            else if (['draft', 'not_started', 'in_progress', 'ended', 'marking'].includes(legacy)) runStatus = legacy;
            else runStatus = 'not_started';
        }

        if (!scoreStatus) {
            if (legacy === 'score_published') scoreStatus = 'published';
            else scoreStatus = 'unpublished';
        }

        if (runStatus === 'marking' && it.markingCompleted === true) runStatus = 'ended';
        if (runStatus === 'ended' && it.needMarking === true && it.markingCompleted !== true) runStatus = 'marking';

        it.runStatus = runStatus;
        it.scoreStatus = scoreStatus;
        return syncLegacyStatus(it);
    };

    const buildAssessmentRunUrl = (it) => {
        const base = (() => {
            if (window.location.protocol === 'file:' || window.location.origin === 'null') {
                const href = String(window.location.href || '');
                return href.replace(/index\.html[\s\S]*$/i, '');
            }
            return `${window.location.origin}${window.location.pathname.replace(/index\\.html$/, '')}`;
        })();
        const testType = encodeURIComponent(it?.content?.testType || '');
        const testId = encodeURIComponent(it?.content?.testId || '');
        const testName = encodeURIComponent(it?.content?.testName || it?.name || '');
        const duration = encodeURIComponent(String(it?.durationMin || 15));
        const pass = encodeURIComponent(String(it?.passPercent || 60));
        const assessmentId = encodeURIComponent(String(it?.id || ''));
        const userId = encodeURIComponent(String((Array.isArray(it?.people) && it.people[0]?.id) ? it.people[0].id : 'stu-001'));
        const studentName = encodeURIComponent(String((Array.isArray(it?.people) && it.people[0]?.name) ? it.people[0].name : '学生'));
        return `${base}mc-assessment-run.html?assessmentId=${assessmentId}&userId=${userId}&studentName=${studentName}&testType=${testType}&testId=${testId}&testName=${testName}&totalScore=100&duration=${duration}&passPercent=${pass}`;
    };

    const closePublishSuccess = () => {
        publishSuccessModal?.classList.add('hidden');
    };

    const openPublishSuccess = (url) => {
        if (!publishSuccessModal || !publishSuccessLink) {
            showToast('发布成功');
            return;
        }
        publishSuccessLink.value = String(url || '');
        publishSuccessModal.classList.remove('hidden');
    };

    const buildQrSvg = (url) => {
        const text = String(url || '');
        // 前后端对接说明：
        // - 分享链接由前端生成（通常是 mc-assessment-run.html?...）
        // - 二维码使用本地 qrcodegen.js 生成，避免依赖外部 CDN
        try {
            const QrCode = window.qrcodegen?.QrCode;
            if (QrCode && text) {
                const qr = QrCode.encodeText(text, QrCode.Ecc.MEDIUM);
                const border = 4;
                const scale = 6;
                const size = (qr.size + border * 2) * scale;
                let d = '';
                for (let y = 0; y < qr.size; y++) {
                    for (let x = 0; x < qr.size; x++) {
                        if (!qr.getModule(x, y)) continue;
                        const xx = (x + border) * scale;
                        const yy = (y + border) * scale;
                        d += `M${xx},${yy}h${scale}v${scale}h-${scale}z`;
                    }
                }
                return `<?xml version="1.0" encoding="UTF-8"?>
<svg xmlns="http://www.w3.org/2000/svg" width="${size}" height="${size}" viewBox="0 0 ${size} ${size}">
  <rect x="0" y="0" width="${size}" height="${size}" fill="#ffffff"/>
  <path d="${d}" fill="#111111"/>
</svg>`;
            }
        } catch {
        }
        return `<?xml version="1.0" encoding="UTF-8"?>
<svg xmlns="http://www.w3.org/2000/svg" width="360" height="360" viewBox="0 0 360 360">
  <rect x="0" y="0" width="360" height="360" fill="#ffffff"/>
  <rect x="24" y="24" width="312" height="312" rx="18" fill="#f6f7fb" stroke="#d9dbe7" stroke-width="2"/>
  <rect x="56" y="56" width="248" height="248" rx="14" fill="#ffffff" stroke="#cfd3e6" stroke-width="2"/>
  <text x="180" y="132" text-anchor="middle" font-size="14" font-family="Arial" fill="#333333">二维码生成不可用</text>
  <text x="180" y="160" text-anchor="middle" font-size="12" font-family="Arial" fill="#666666">请使用链接访问</text>
  <foreignObject x="76" y="178" width="208" height="110">
    <div xmlns="http://www.w3.org/1999/xhtml" style="font-size:10px;line-height:1.4;color:#333;word-break:break-all;text-align:center;">${text.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;')}</div>
  </foreignObject>
</svg>`;
    };

    const downloadQrPlaceholder = (url, filename) => {
        const safeName = String(filename || '二维码').replace(/[\\\/:*?"<>|]/g, '_');
        const svg = buildQrSvg(url);
        try {
            const blob = new Blob([svg], { type: 'image/svg+xml;charset=utf-8' });
            const dlUrl = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = dlUrl;
            a.download = `${safeName}.svg`;
            document.body.appendChild(a);
            a.click();
            a.remove();
            setTimeout(() => URL.revokeObjectURL(dlUrl), 1000);
        } catch {
        }
    };

    let currentShareUrl = '';

    const closeLinkModal = () => linkModal.classList.add('hidden');
    const openLinkModal = (url) => {
        currentShareUrl = String(url || '');
        linkInput.value = currentShareUrl;
        linkModal.classList.remove('hidden');
    };

    const closeQrModal = () => qrModal.classList.add('hidden');
    const openQrModal = (url) => {
        currentShareUrl = String(url || '');
        const svg = buildQrSvg(currentShareUrl).replace(/^<\?xml[\s\S]*?\?>\s*/i, '');
        qrBox.innerHTML = svg;
        qrModal.classList.remove('hidden');
    };

    const ensureScopeModal = () => {
        let modal = document.getElementById('am-scope-modal');
        if (!modal) {
            document.body.insertAdjacentHTML('beforeend', `
                <div class="modal hidden" id="am-scope-modal">
                    <div class="modal-content" style="max-width:980px;width:92vw;">
                        <div class="modal-header">
                            <h3 style="margin:0;">发布范围版本 / 快照</h3>
                            <button class="btn-icon" type="button" data-am-scope-close><i class="ri-close-line"></i></button>
                        </div>
                        <div class="modal-body" style="display:grid;grid-template-columns:1fr 1fr;gap:14px;">
                            <div>
                                <div id="am-scope-meta" style="margin-bottom:8px;color:rgba(17,17,17,.62);font-size:12px;"></div>
                                <div style="border:1px solid var(--border-color);border-radius:var(--radius-md);overflow:hidden;">
                                    <div style="display:flex;gap:10px;align-items:center;justify-content:space-between;padding:10px 12px;background:rgba(17,17,17,.03);">
                                        <div style="font-weight:600;">范围版本列表</div>
                                        <button class="btn btn-outline btn-sm" type="button" data-am-scope-refresh>刷新</button>
                                    </div>
                                    <div style="max-height:380px;overflow:auto;">
                                        <table class="table" style="width:100%;">
                                            <thead>
                                                <tr>
                                                    <th style="width:90px;">版本</th>
                                                    <th>创建人</th>
                                                    <th style="width:160px;">创建时间</th>
                                                    <th style="width:220px;">操作</th>
                                                </tr>
                                            </thead>
                                            <tbody id="am-scope-versions-body"></tbody>
                                        </table>
                                    </div>
                                </div>
                                <div style="margin-top:10px;border:1px solid var(--border-color);border-radius:var(--radius-md);overflow:hidden;">
                                    <div style="display:flex;gap:10px;align-items:center;justify-content:space-between;padding:10px 12px;background:rgba(17,17,17,.03);">
                                        <div style="font-weight:600;">快照版本（assessment_participant.scope_version）</div>
                                    </div>
                                    <div id="am-scope-snapshots" style="padding:10px 12px;color:rgba(17,17,17,.72);font-size:12px;"></div>
                                </div>
                            </div>
                            <div style="border:1px solid var(--border-color);border-radius:var(--radius-md);overflow:hidden;">
                                <div style="display:flex;gap:10px;align-items:center;justify-content:space-between;padding:10px 12px;background:rgba(17,17,17,.03);">
                                    <div style="font-weight:600;">规则预览</div>
                                    <button class="btn btn-outline btn-sm" type="button" data-am-scope-copy>复制</button>
                                </div>
                                <pre id="am-scope-rules" style="margin:0;padding:10px 12px;max-height:520px;overflow:auto;background:#fff;"></pre>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button class="btn btn-outline" type="button" data-am-scope-close>关闭</button>
                        </div>
                    </div>
                </div>
            `);
            modal = document.getElementById('am-scope-modal');
        }
        const close = () => modal?.classList.add('hidden');
        modal?.querySelectorAll('[data-am-scope-close]')?.forEach(btn => btn.addEventListener('click', close));
        modal?.addEventListener('click', (e) => { if (e.target === modal) close(); });
        return {
            modal,
            close,
            metaEl: modal.querySelector('#am-scope-meta'),
            bodyEl: modal.querySelector('#am-scope-versions-body'),
            rulesEl: modal.querySelector('#am-scope-rules'),
            snapshotEl: modal.querySelector('#am-scope-snapshots'),
            refreshBtn: modal.querySelector('[data-am-scope-refresh]'),
            copyBtn: modal.querySelector('[data-am-scope-copy]')
        };
    };

    const openScopeModal = async (it) => {
        const aid = String(it?.id || '').trim();
        if (!aid) return;
        const m = ensureScopeModal();
        m.rulesEl.textContent = '';
        m.modal.classList.remove('hidden');

        const render = async () => {
            const locked = Math.max(0, Number(it?.scopeVersionLocked || 0) || 0);
            let versions = [];
            let snapshots = [];
            try { versions = await apiRequest(`/api/assessments/${encodeURIComponent(aid)}/publish-scope/versions`); } catch { versions = []; }
            try { snapshots = await apiRequest(`/api/assessments/${encodeURIComponent(aid)}/snapshot-versions`); } catch { snapshots = []; }

            const cur = (Array.isArray(versions) ? versions : []).find(v => Number(v?.isCurrent || 0) === 1) || null;
            const curV = Math.max(0, Number(cur?.version || 0) || 0);
            m.metaEl.textContent = `测评：${aid}    当前范围版本：${curV > 0 ? `v${curV}` : '-'}    已锁定：${locked > 0 ? `v${locked}` : '-'}`;
            const snapText = (Array.isArray(snapshots) && snapshots.length)
                ? snapshots.map(v => `v${v}`).join('、')
                : '暂无快照';
            m.snapshotEl.textContent = snapText;

            const rows = (Array.isArray(versions) ? versions : []).slice().sort((a, b) => Number(b?.version || 0) - Number(a?.version || 0));
            m.bodyEl.innerHTML = rows.map(v => {
                const ver = Math.max(0, Number(v?.version || 0) || 0);
                const isCur = Number(v?.isCurrent || 0) === 1;
                const by = String(v?.createdBy || '');
                const at = String(v?.createdAt || '');
                return `
                    <tr>
                        <td>${ver > 0 ? `v${ver}` : '-' } ${isCur ? '<span class="rc-tag rc-tag--green" style="margin-left:6px;">current</span>' : ''}</td>
                        <td>${escapeHtml(by || '-')}</td>
                        <td>${escapeHtml(at || '-')}</td>
                        <td style="display:flex;gap:8px;flex-wrap:wrap;">
                            <button class="btn btn-outline btn-sm" type="button" data-am-scope-act="view" data-am-scope-ver="${ver}">查看规则</button>
                            <button class="btn btn-primary btn-sm" type="button" data-am-scope-act="snapshot" data-am-scope-ver="${ver}">生成快照并锁定</button>
                        </td>
                    </tr>
                `;
            }).join('') || `<tr><td colspan="4" style="color:rgba(17,17,17,.58);padding:12px;">暂无版本（请先保存发布范围）。</td></tr>`;
        };

        if (!m.modal.dataset.inited) {
            m.modal.dataset.inited = '1';
            m.refreshBtn.addEventListener('click', () => render());
            m.copyBtn.addEventListener('click', async () => {
                const txt = String(m.rulesEl.textContent || '');
                if (!txt) return;
                await copyText(txt);
                showToast('已复制');
            });
            m.bodyEl.addEventListener('click', async (e) => {
                const btn = e.target.closest?.('[data-am-scope-act]');
                if (!btn) return;
                const act = btn.getAttribute('data-am-scope-act');
                const ver = Math.max(0, Number(btn.getAttribute('data-am-scope-ver') || 0) || 0);
                if (!ver) return;
                if (act === 'view') {
                    try {
                        const rules = await apiRequest(`/api/assessments/${encodeURIComponent(aid)}/publish-scope?version=${encodeURIComponent(String(ver))}`);
                        m.rulesEl.textContent = JSON.stringify(rules || [], null, 2);
                    } catch (err) {
                        showToast(`获取规则失败：${err?.message || err}`, 'error');
                    }
                }
                if (act === 'snapshot') {
                    const ok = await (window.UiDialog?.confirm?.(`确认生成 v${ver} 快照并锁定为本次测评范围？`) ?? Promise.resolve(confirm(`确认生成 v${ver} 快照并锁定为本次测评范围？`)));
                    if (!ok) return;
                    try {
                        await apiRequest(`/api/assessments/${encodeURIComponent(aid)}/snapshot-roster?version=${encodeURIComponent(String(ver))}&lock=true`, { method: 'POST' });
                        await refreshAssessmentsFromBackend({ keepActive: true });
                        const latest = getItemById(activeId);
                        if (latest) it.scopeVersionLocked = latest.scopeVersionLocked;
                        showToast('已生成快照并锁定');
                        await render();
                    } catch (err) {
                        showToast(`生成快照失败：${err?.message || err}`, 'error');
                    }
                }
            });
        }

        await render();
    };

    const loadStore = () => {
        try {
            const raw = sessionStorage.getItem('amDemoAssessments');
            if (!raw) return null;
            const parsed = JSON.parse(raw);
            return Array.isArray(parsed) ? parsed : null;
        } catch {
            return null;
        }
    };
    const saveStore = (items) => {
        try { sessionStorage.setItem('amDemoAssessments', JSON.stringify(items || [])); } catch { }
    };

    const API_BASE = (location.protocol === 'file:' || location.origin === 'null') ? 'http://localhost:8080' : '';
    const API_CREDENTIALS = API_BASE ? 'omit' : 'include';
    const apiRequest = async (url, options) => {
        const tokenName = String(sessionStorage.getItem('tokenName') || 'satoken').trim() || 'satoken';
        const tokenValue = String(sessionStorage.getItem('tokenValue') || '').trim();
        const baseHeaders = { 'Content-Type': 'application/json' };
        if (tokenValue) baseHeaders[tokenName] = tokenValue;
        const res = await fetch(`${API_BASE}${url}`, {
            method: 'GET',
            credentials: API_CREDENTIALS,
            headers: baseHeaders,
            ...(options || {})
        });
        const text = await res.text();
        let json;
        try { json = JSON.parse(text); } catch { json = null; }
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        if (json && typeof json === 'object' && Object.prototype.hasOwnProperty.call(json, 'code')) {
            if (json.code === 40100) {
                const u = `login.html?returnUrl=${encodeURIComponent(location.href)}`;
                window.location.replace(u);
                throw new Error('未登录');
            }
            if (json.code !== 0) throw new Error(String(json.message || '请求失败'));
            return json.data;
        }
        return json;
    };

    // 试卷选项（用于“新建测评”选择试卷）：
    // - 优先从后端 /api/papers 拉取，保证“题库→试卷库→测评管理”按顺序验收可复现
    // - 后端不可用时，降级使用原有内置演示选项
    let paperOptionsLoaded = false;
    let paperOptionsJob = [];
    let paperOptionsRegular = [];
    const loadPaperOptions = async () => {
        try {
            const [evalList, normalList] = await Promise.all([
                apiRequest('/api/papers?type=evaluation').catch(() => []),
                apiRequest('/api/papers?type=normal').catch(() => [])
            ]);
            const mapPaperOption = (p) => ({
                id: String(p?.id || ''),
                name: String(p?.name || '').trim() || '未命名试卷',
                status: String(p?.status || 'draft')
            });
            paperOptionsJob = Array.isArray(evalList) ? evalList.map(mapPaperOption).filter(x => x.id) : [];
            paperOptionsRegular = Array.isArray(normalList) ? normalList.map(mapPaperOption).filter(x => x.id) : [];
            paperOptionsLoaded = true;
        } catch {
            paperOptionsLoaded = false;
        }
    };

    const demoPeople = [
        { id: 'stu-001', name: '张三', className: '计应2301' },
        { id: 'stu-002', name: '李四', className: '计应2301' },
        { id: 'stu-003', name: '王五', className: '计应2302' },
        { id: 'stu-004', name: '赵六', className: '计应2302' },
        { id: 'stu-005', name: '钱七', className: '大数据2301' },
        { id: 'stu-006', name: '孙八', className: '大数据2301' }
    ];

    const demoGraders = [
        { id: 'tch-001', name: '刘老师', className: '教务处', code: 'T001' },
        { id: 'tch-002', name: '周老师', className: '信息工程学院', code: 'T002' },
        { id: 'tch-003', name: '吴老师', className: '经济管理学院', code: 'T003' }
    ];

    const makeDefault = () => ([
        {
            id: 'am-001',
            name: '岗位技能测评-数据分析（必测）',
            type: 'job',
            required: true,
            runStatus: 'in_progress',
            scoreStatus: 'unpublished',
            status: 'in_progress',
            startAt: `${fmtYmd(new Date(Date.now() - 2 * 86400000))} 08:00`,
            endAt: `${fmtYmd(new Date(Date.now() + 3 * 86400000))} 23:59`,
            maxAttempts: 1,
            attemptStrategy: 'last',
            content: { testType: 'job', testId: 'demo-model-completed', testName: '数据分析岗位模型' },
            needMarking: true,
            markingCompleted: false,
            createdAt: fmtNow(),
            people: demoPeople.slice(0, 4).map((p, idx) => ({ ...p, status: idx === 0 ? 'submitted' : (idx === 1 ? 'in_progress' : 'not_started') }))
        },
        {
            id: 'am-002',
            name: '性格测评（非必测）',
            type: 'personality',
            required: false,
            runStatus: 'not_started',
            scoreStatus: 'unpublished',
            status: 'not_started',
            startAt: `${fmtYmd(new Date(Date.now() + 1 * 86400000))} 08:00`,
            endAt: `${fmtYmd(new Date(Date.now() + 7 * 86400000))} 23:59`,
            maxAttempts: 1,
            attemptStrategy: 'last',
            content: { testType: 'personality', testId: 'personality-001', testName: '性格测评测试' },
            needMarking: false,
            markingCompleted: true,
            createdAt: fmtNow(),
            people: demoPeople.slice(2, 6).map(p => ({ ...p, status: 'not_started' }))
        },
        {
            id: 'am-003',
            name: '常规测评-期中测评（草稿）',
            type: 'regular',
            required: true,
            runStatus: 'draft',
            scoreStatus: 'unpublished',
            status: 'draft',
            startAt: `${fmtYmd(new Date(Date.now() + 5 * 86400000))} 08:00`,
            endAt: `${fmtYmd(new Date(Date.now() + 10 * 86400000))} 23:59`,
            maxAttempts: 1,
            attemptStrategy: 'last',
            content: { testType: 'job', testId: 'demo-model-ended', testName: 'Web 前端开发岗位模型' },
            needMarking: true,
            markingCompleted: false,
            createdAt: fmtNow(),
            people: []
        },
        {
            id: 'am-004',
            name: '岗位技能测评-网络安全（可发布成绩）',
            type: 'job',
            required: true,
            runStatus: 'ended',
            scoreStatus: 'unpublished',
            status: 'can_publish',
            startAt: `${fmtYmd(new Date(Date.now() - 12 * 86400000))} 08:00`,
            endAt: `${fmtYmd(new Date(Date.now() - 6 * 86400000))} 23:59`,
            maxAttempts: 2,
            attemptStrategy: 'best',
            content: { testType: 'job', testId: 'demo-model-completed', testName: '数据分析岗位模型' },
            needMarking: true,
            markingCompleted: true,
            createdAt: fmtNow(),
            people: demoPeople.slice(0, 6).map((p, idx) => ({ ...p, status: idx % 2 === 0 ? 'submitted' : 'to_mark' }))
        }
    ]);

    let items = loadStore();
    if (!items) {
        items = makeDefault();
        saveStore(items);
    }
    items = (Array.isArray(items) ? items : []).map(normalizeAssessmentItem);
    saveStore(items);

    const refreshAssessmentsFromBackend = async ({ keepActive = true } = {}) => {
        try {
            const remote = await apiRequest('/api/assessments');
            if (!Array.isArray(remote) || remote.length === 0) return;
            items = remote.map(normalizeAssessmentItem);
            saveStore(items);
            if (keepActive && activeId) {
                const it = getItemById(activeId);
                if (it) renderDetail(it);
                else showList();
                return;
            }
            if (!activeId) renderList();
        } catch {
        }
    };

    // 初始化：拉取后端测评列表覆盖演示数据；并预加载试卷选项供“新建测评”使用
    refreshAssessmentsFromBackend({ keepActive: true });
    loadPaperOptions();
    try {
        const seeded = sessionStorage.getItem('amListSeeded:v1') === '1';
        if (!seeded) {
            const existing = new Set(items.map(x => String(x?.id || '')));
            const mkId = (base) => {
                let n = Number(base) || 1;
                let id = `am-demo-${String(n).padStart(3, '0')}`;
                while (existing.has(id)) {
                    n += 1;
                    id = `am-demo-${String(n).padStart(3, '0')}`;
                }
                existing.add(id);
                return id;
            };
            const mkPeople = (count, statuses) => demoPeople.slice(0, count).map((p, idx) => ({ ...p, status: statuses[idx] || statuses[statuses.length - 1] || 'not_started' }));
            const now = Date.now();
            const extra = [
                {
                    id: mkId(10),
                    name: '岗位技能测评-网络安全提升训练',
                    type: 'job',
                    required: true,
                    runStatus: 'not_started',
                    scoreStatus: 'unpublished',
                    status: 'not_started',
                    startAt: `${fmtYmd(new Date(now + 2 * 86400000))} 08:00`,
                    endAt: `${fmtYmd(new Date(now + 5 * 86400000))} 23:59`,
                    maxAttempts: 1,
                    attemptStrategy: 'last',
                    content: { testType: 'job', testId: 'demo-model-completed', testName: '网络安全岗位模型' },
                    needMarking: true,
                    markingCompleted: false,
                    graders: ['tch-001'],
                    createdAt: fmtNow(),
                    people: mkPeople(6, ['not_started', 'not_started', 'not_started', 'not_started', 'not_started', 'not_started'])
                },
                {
                    id: mkId(11),
                    name: '常规测评-专项训练（Python 基础）',
                    type: 'regular',
                    required: false,
                    runStatus: 'in_progress',
                    scoreStatus: 'unpublished',
                    status: 'in_progress',
                    startAt: `${fmtYmd(new Date(now - 1 * 86400000))} 08:00`,
                    endAt: `${fmtYmd(new Date(now + 1 * 86400000))} 23:59`,
                    maxAttempts: 2,
                    attemptStrategy: 'last',
                    content: { testType: 'job', testId: 'demo-model-ended', testName: 'Python 基础模型' },
                    needMarking: true,
                    markingCompleted: false,
                    graders: ['tch-002'],
                    createdAt: fmtNow(),
                    people: mkPeople(6, ['submitted', 'to_mark', 'in_progress', 'not_started', 'not_started', 'submitted'])
                },
                {
                    id: mkId(12),
                    name: '性格测评（霍兰德）',
                    type: 'personality',
                    required: false,
                    runStatus: 'in_progress',
                    scoreStatus: 'unpublished',
                    status: 'in_progress',
                    startAt: `${fmtYmd(new Date(now - 1 * 86400000))} 08:00`,
                    endAt: `${fmtYmd(new Date(now + 6 * 86400000))} 23:59`,
                    maxAttempts: 1,
                    attemptStrategy: 'last',
                    content: { testType: 'personality', testId: 'personality-001', testName: '霍兰德职业兴趣测评' },
                    needMarking: false,
                    markingCompleted: true,
                    createdAt: fmtNow(),
                    people: mkPeople(6, ['submitted', 'submitted', 'not_started', 'not_started', 'submitted', 'in_progress'])
                },
                {
                    id: mkId(13),
                    name: '常规测评-期末复习测评',
                    type: 'regular',
                    required: true,
                    runStatus: 'ended',
                    scoreStatus: 'unpublished',
                    status: 'can_publish',
                    startAt: `${fmtYmd(new Date(now - 10 * 86400000))} 08:00`,
                    endAt: `${fmtYmd(new Date(now - 7 * 86400000))} 23:59`,
                    maxAttempts: 1,
                    attemptStrategy: 'last',
                    content: { testType: 'job', testId: 'demo-model-completed', testName: '综合能力模型' },
                    needMarking: true,
                    markingCompleted: true,
                    graders: ['tch-003'],
                    createdAt: fmtNow(),
                    people: mkPeople(6, ['submitted', 'submitted', 'to_mark', 'submitted', 'to_mark', 'submitted'])
                },
                {
                    id: mkId(14),
                    name: '岗位技能测评-数据分析（已发布成绩）',
                    type: 'job',
                    required: true,
                    runStatus: 'ended',
                    scoreStatus: 'published',
                    status: 'score_published',
                    startAt: `${fmtYmd(new Date(now - 20 * 86400000))} 08:00`,
                    endAt: `${fmtYmd(new Date(now - 16 * 86400000))} 23:59`,
                    maxAttempts: 1,
                    attemptStrategy: 'last',
                    content: { testType: 'job', testId: 'demo-model-completed', testName: '数据分析岗位模型' },
                    needMarking: true,
                    markingCompleted: true,
                    graders: ['tch-001'],
                    createdAt: fmtNow(),
                    people: mkPeople(6, ['submitted', 'submitted', 'submitted', 'submitted', 'submitted', 'submitted'])
                }
            ];
            items = extra.concat(items).map(normalizeAssessmentItem);
            saveStore(items);
            sessionStorage.setItem('amListSeeded:v1', '1');
        }
    } catch {
    }

    window.addEventListener('amStoreUpdated', () => {
        const next = loadStore();
        if (!next) return;
        items = (Array.isArray(next) ? next : []).map(normalizeAssessmentItem);
        if (activeId) {
            const it = getItemById(activeId);
            if (it) renderDetail(it);
            else showList();
            return;
        }
        renderList();
    });
    let activeId = '';
    let editor = null;
    let addPeopleSelection = new Set();

    const getItemById = (id) => items.find(x => String(x.id) === String(id)) || null;
    const persist = () => saveStore(items);

    const computeDoneCount = (it) => {
        const people = Array.isArray(it?.people) ? it.people : [];
        const done = people.filter(p => getPeopleUiStatus(it, p) !== 'unfinished').length;
        return { total: people.length, done };
    };

    const renderList = () => {
        const q = String(searchInput.value || '').trim();
        const st = statusFilter.value || 'all';
        const ss = scoreFilter.value || 'all';
        const tp = typeFilter.value || 'all';
        const req = requiredFilter.value || 'all';
        const filtered = (items || []).filter(it => {
            if (q && !String(it.name || '').includes(q)) return false;
            if (st !== 'all' && String(it.runStatus || it.status) !== st) return false;
            if (ss !== 'all' && String(it.scoreStatus || 'unpublished') !== ss) return false;
            if (tp !== 'all' && String(it.type) !== tp) return false;
            if (req !== 'all') {
                const want = req === 'required';
                if (!!it.required !== want) return false;
            }
            return true;
        });

        tableBody.innerHTML = filtered.map(it => {
            const { total, done } = computeDoneCount(it);
            const runStatus = String(it.runStatus || it.status || 'not_started');
            const scoreStatus = String(it.scoreStatus || 'unpublished');
            const canDelete = runStatus === 'draft';
            const canShare = runStatus !== 'draft' && runStatus !== 'ended';
            const showPublish = runStatus === 'ended' && scoreStatus === 'unpublished';
            const canPublishInRow = showPublish && canPublishScore(it);
            const timeText = `${String(it.startAt || '--')} ~ ${String(it.endAt || '--')}`;
            const requiredText = it.required ? '必测' : '非必测';
            const requiredBadge = `<span class="am-required-badge ${it.required ? 'required' : 'optional'}">${requiredText}</span>`;
            const runBadge = `<span class="am-status-badge st-${runStatus}">${runStatusLabel(runStatus)}</span>`;
            const scoreBadge = `<span class="am-status-badge ${scoreStatus === 'published' ? 'st-score_published' : 'st-ended'}">${scoreStatus === 'published' ? '成绩已发布' : '成绩未发布'}</span>`;
            const delTitle = canDelete ? '' : '仅草稿可删除';
            const shareTitle = canShare ? '' : (runStatus === 'draft' ? '草稿无链接/二维码' : '已结束不可分享');
            const publishTitle = canPublishInRow ? '' : '未满足发布条件';
            return `
                <tr data-am-id="${String(it.id)}">
                    <td>${String(it.name || '')}</td>
                    <td>${typeLabel(it.type)}</td>
                    <td>${requiredBadge}</td>
                    <td>${timeText}</td>
                    <td style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;">${runBadge}${scoreBadge}</td>
                    <td>${done}/${total}</td>
                    <td>
                        <button class="btn btn-outline btn-sm am-action-btn am-act-detail" type="button" data-am-action="detail">查看详情</button>
                        <button class="btn btn-outline btn-sm am-action-btn" type="button" data-am-action="clone">复制</button>
                        <button class="btn btn-outline btn-sm am-action-btn am-act-copy" type="button" data-am-action="copy_link" ${canShare ? '' : 'disabled'} title="${shareTitle}">复制链接</button>
                        <button class="btn btn-outline btn-sm am-action-btn am-act-qr" type="button" data-am-action="qr" ${canShare ? '' : 'disabled'} title="${shareTitle}">生成二维码</button>
                        ${showPublish ? `<button class="btn btn-outline btn-sm am-action-btn am-act-publish" type="button" data-am-action="publish_scores" ${canPublishInRow ? '' : 'disabled'} title="${publishTitle}">发布成绩</button>` : ''}
                        ${scoreStatus === 'published' ? `<button class="btn btn-outline btn-sm am-action-btn am-act-withdraw" type="button" data-am-action="withdraw_scores">撤回成绩</button>` : ''}
                        <button class="btn btn-outline btn-sm am-action-btn am-act-delete" type="button" data-am-action="delete" ${canDelete ? '' : 'disabled'} title="${delTitle}">删除</button>
                    </td>
                </tr>
            `;
        }).join('');
    };

    const showList = () => {
        listPanel.classList.remove('hidden');
        editorPanel.classList.add('hidden');
        detailPanel.classList.add('hidden');
        activeId = '';
        renderList();
    };

    // 复制测评（优先后端 clone，失败则前端本地复制）：
    // - 后端复制可保证刷新后仍存在，属于“源头可验收”的关键能力
    const cloneAssessment = async (it) => {
        if (!it) return null;
        try {
            const newId = await apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}/clone`, { method: 'POST' });
            await refreshAssessmentsFromBackend({ keepActive: false });
            return String(newId || '');
        } catch (e) {
            const copy = JSON.parse(JSON.stringify(it));
            copy.id = `am-${Date.now()}`;
            copy.name = `${String(it.name || '')}（复制）`;
            copy.runStatus = 'draft';
            copy.status = 'draft';
            copy.scoreStatus = 'unpublished';
            copy.startAt = '';
            copy.endAt = '';
            (Array.isArray(copy.people) ? copy.people : []).forEach(p => {
                p.status = 'not_started';
                delete p.submittedAt;
                delete p.score;
                delete p.reviewed;
                delete p.marked;
                delete p.lastAttemptId;
            });
            normalizeAssessmentItem(copy);
            items.unshift(copy);
            persist();
            renderList();
            showToast(`后端复制失败，已使用本地复制：${e?.message || e}`, 'warning');
            return copy.id;
        }
    };

    const majorFromClass = (cls) => {
        const v = String(cls || '');
        if (v.includes('计应')) return '软件工程';
        if (v.includes('大数据')) return '大数据技术';
        return '电子商务';
    };

    const hashNum = (s) => {
        const str = String(s || '');
        let h = 0;
        for (let i = 0; i < str.length; i += 1) {
            h = (h * 31 + str.charCodeAt(i)) >>> 0;
        }
        return h || 1;
    };

    const ensureMetrics = (p) => {
        if (!p) return;
        const seed = hashNum(`${p.id}|${p.name}|${p.className}`);
        const r1 = (seed % 1000) / 1000;
        const r2 = ((seed >>> 10) % 1000) / 1000;
        if (p.majorName == null) p.majorName = majorFromClass(p.className);
        if (p.code == null) p.code = `2026${String((seed % 9999) + 1).padStart(4, '0')}`;
        if (p.durationMin == null) {
            if (p.status === 'submitted' || p.status === 'to_mark') p.durationMin = Math.round(8 + r1 * 22);
            else if (p.status === 'in_progress') p.durationMin = Math.round(2 + r1 * 10);
            else p.durationMin = null;
        }
        if (p.score == null) {
            if (p.status === 'submitted' || p.status === 'to_mark') p.score = Math.round(60 + r2 * 40);
            else p.score = null;
        }
    };

    const statusSortRank = (s) => {
        const map = { unfinished: 1, to_review: 2, done: 3 };
        return map[String(s || '')] || 0;
    };

    const fmtDuration = (min) => {
        const n = Number(min);
        if (!Number.isFinite(n)) return '--';
        return `${n} 分钟`;
    };

    const parseTimeText = (s) => {
        const v = String(s || '').trim();
        if (!v) return NaN;
        const iso = v.includes('T') ? v : v.replace(' ', 'T');
        const d = new Date(iso);
        const ts = d.getTime();
        return Number.isFinite(ts) ? ts : NaN;
    };

    const toLocalInputValue = (s) => {
        const v = String(s || '').trim();
        if (!v) return '';
        return v.includes('T') ? v : v.replace(' ', 'T');
    };

    const fromLocalInputValue = (s) => String(s || '').trim().replace('T', ' ');

    const getDetailEditMode = (it) => {
        const now = Date.now();
        const startTs = parseTimeText(it?.startAt);
        const endTs = parseTimeText(it?.endAt);
        if (Number.isFinite(endTs) && now >= endTs) return 'ended';
        if (Number.isFinite(startTs) && now >= startTs) return 'in_progress';
        return 'not_started';
    };

    const participantsState = {
        className: 'all',
        majorName: 'all',
        status: 'all',
        q: '',
        sortKey: '',
        sortDir: 'asc',
        selectedIds: new Set()
    };

    const updateSortIndicators = () => {
        document.querySelectorAll('.am-sort-ind').forEach(el => {
            const key = el.getAttribute('data-am-ind');
            if (!key) return;
            el.classList.remove('asc', 'desc', 'none');
            if (participantsState.sortKey !== key) el.classList.add('none');
            else el.classList.add(participantsState.sortDir === 'desc' ? 'desc' : 'asc');
        });
    };

    const renderParticipants = (it) => {
        // 需求文档 5.1.1.26：参与名单以 /api/assessments/{id}/participants 为准，避免继续使用前端演示 people。
        const people = Array.isArray(participantsState.remoteItems) ? participantsState.remoteItems : [];

        const classes = Array.from(new Set(people.map(p => String(p.className || '')).filter(Boolean))).sort();
        const majors = Array.from(new Set(people.map(p => String(p.majorName || '')).filter(Boolean))).sort();
        const statuses = [
            { v: 'all', t: '全部状态' },
            { v: 'unfinished', t: '未完成' },
            { v: 'to_review', t: '待批阅' },
            { v: 'done', t: '已完成' }
        ];

        peopleFilterClass.innerHTML = ['<option value="all">全部班级</option>'].concat(classes.map(c => `<option value="${c}">${c}</option>`)).join('');
        peopleFilterMajor.innerHTML = ['<option value="all">全部专业</option>'].concat(majors.map(m => `<option value="${m}">${m}</option>`)).join('');
        peopleFilterStatus.innerHTML = statuses.map(x => `<option value="${x.v}">${x.t}</option>`).join('');
        peopleFilterClass.value = participantsState.className;
        peopleFilterMajor.value = participantsState.majorName;
        peopleFilterStatus.value = participantsState.status;
        peopleSearchInput.value = participantsState.q;

        const q = String(participantsState.q || '').trim();
        let rows = people.map(p => ({
            id: String(p?.userId ?? p?.id ?? '').trim(),
            name: String(p?.name || ''),
            code: String(p?.code || ''),
            className: String(p?.className || ''),
            majorName: String(p?.majorName || ''),
            status: String(p?.status || ''),
            submittedAt: p?.submittedAt || null,
            score: p?.score == null ? null : Number(p.score),
            attemptId: p?.attemptId == null ? null : Number(p.attemptId)
        })).filter(p => p.id).filter(p => {
            if (participantsState.className !== 'all' && String(p.className || '') !== participantsState.className) return false;
            if (participantsState.majorName !== 'all' && String(p.majorName || '') !== participantsState.majorName) return false;
            const uiStatus = getPeopleUiStatus(it, p);
            if (participantsState.status !== 'all' && uiStatus !== participantsState.status) return false;
            if (q) {
                const hay = `${p.name || ''}${p.code || ''}${p.className || ''}${p.majorName || ''}`;
                if (!hay.includes(q)) return false;
            }
            return true;
        });

        if (participantsState.sortKey) {
            const dir = participantsState.sortDir === 'desc' ? -1 : 1;
            const key = participantsState.sortKey;
            rows = rows.slice().sort((a, b) => {
                if (key === 'status') return (statusSortRank(getPeopleUiStatus(it, a)) - statusSortRank(getPeopleUiStatus(it, b))) * dir;
                if (key === 'score') return ((Number(a.score) || -1) - (Number(b.score) || -1)) * dir;
                if (key === 'duration') return 0;
                return 0;
            });
        }

        if (peopleBody) {
            peopleBody.innerHTML = rows.map(p => `
                <tr>
                    <td><input type="checkbox" data-am-person-select="1" data-am-person-id="${String(p.id || '')}" ${participantsState.selectedIds.has(String(p.id || '')) ? 'checked' : ''}></td>
                    <td>${String(p.name || '')}</td>
                    <td>${String(p.className || '')}</td>
                    <td>${peopleStatusLabel(getPeopleUiStatus(it, p))}</td>
                    <td>${p.score == null ? '--' : String(p.score)}</td>
                    <td>${p.submittedAt ? fmtYmd(p.submittedAt) : '--'}</td>
                    <td>
                        <button class="btn btn-primary btn-sm" type="button" data-am-person-action="remind" data-am-person-id="${String(p.id || '')}" ${getPeopleUiStatus(it, p) === 'unfinished' ? '' : 'disabled'}>提醒</button>
                        <button class="btn btn-outline btn-sm" type="button" data-am-person-action="view" data-am-person-id="${String(p.id || '')}">查看</button>
                        ${getPeopleUiStatus(it, p) === 'unfinished' ? '' : `<button class="btn btn-outline btn-sm" type="button" data-am-person-action="export" data-am-person-id="${String(p.id || '')}">导出作答记录</button>`}
                    </td>
                </tr>
            `).join('');
        }

        const visibleIds = rows.map(p => String(p.id || '')).filter(Boolean);
        const allVisibleSelected = visibleIds.length > 0 && visibleIds.every(id => participantsState.selectedIds.has(id));
        const anyVisibleSelected = visibleIds.some(id => participantsState.selectedIds.has(id));
        if (peopleSelectAll) {
            peopleSelectAll.checked = allVisibleSelected;
            peopleSelectAll.indeterminate = !allVisibleSelected && anyVisibleSelected;
        }

        const remindableVisibleSelected = rows.some(p => {
            const id = String(p.id || '');
            if (!participantsState.selectedIds.has(id)) return false;
            return getPeopleUiStatus(it, p) === 'unfinished';
        });
        setBtnEnabled(remindBatchBtn, remindableVisibleSelected, '仅未完成考生可提醒');
        const exportableSelected = rows.some(p => participantsState.selectedIds.has(String(p.id || '')) && getPeopleUiStatus(it, p) !== 'unfinished');
        setBtnEnabled(exportBatchBtn, exportableSelected, '请选择已提交考生');

        updateSortIndicators();
    };

    const renderSettings = (it) => {
        if (!it || !settingsForm) return;
        normalizeAssessmentItem(it);
        const mode = getDetailEditMode(it);
        const canEditAll = mode === 'not_started';
        const canEditSome = mode === 'in_progress';
        const canEditPeople = canEditAll;
        const canEditEndAt = canEditAll || canEditSome;
        const canEditRemind = canEditAll || canEditSome;

        const people = Array.isArray(it?.people) ? it.people : [];
        people.forEach(ensureMetrics);
        const selectedCount = people.length;
        const lockedScopeVersion = Math.max(0, Number(it?.scopeVersionLocked || 0) || 0);

        const type = String(it?.type || '');
        const isPersonality = type === 'personality';
        const durationMin = Number.isFinite(Number(it?.durationMin)) ? Number(it.durationMin) : 15;
        const passPercent = Number.isFinite(Number(it?.passPercent)) ? Number(it.passPercent) : 60;
        const maxAttempts = Number.isFinite(Number(it?.maxAttempts)) ? Number(it.maxAttempts) : 1;
        const scoreRule = String(it?.attemptStrategy || 'last');
        const remindMode = String(it?.remindMode || 'none');
        const remindBeforeHours = Number.isFinite(Number(it?.remindBeforeHours)) && Number(it.remindBeforeHours) > 0 ? Number(it.remindBeforeHours) : 24;
        const viewPolicy = String(it?.viewPolicy || 'after_publish');
        const markingTimeLimit = String(it?.markingTimeLimit || 'after_end');
        const graders = Array.isArray(it?.graders) ? it.graders : [];
        const graderCount = graders.length;

        const contentLabel = isPersonality ? '性格测评内容' : '测评内容';
        const contentText = String(it?.content?.testName || it?.content?.paperName || it?.content?.testId || '--');

        settingsForm.innerHTML = `
            <div class="am-editor-section">
                <div class="am-editor-section-title">基本信息</div>
                <div class="form-group">
                    <label>测评名称 <span class="required">*</span></label>
                    <input type="text" class="form-input" id="am-settings-name-input" value="${String(it?.name || '')}" placeholder="请输入测评名称" ${canEditAll ? '' : 'disabled'}>
                </div>
                <div class="form-group">
                    <label>测评类型</label>
                    <input type="text" class="form-input" value="${typeLabel(type)}" disabled>
                </div>
                <div class="form-group">
                    <label>${contentLabel}</label>
                    <input type="text" class="form-input" value="${contentText}" disabled>
                </div>
                <div class="form-group">
                    <label>任务属性 <span class="required">*</span></label>
                    <div class="radio-group">
                        <label class="radio-label"><input type="radio" name="am-settings-required" value="required" ${it?.required === true ? 'checked' : ''} ${canEditAll ? '' : 'disabled'}> 必测</label>
                        <label class="radio-label"><input type="radio" name="am-settings-required" value="optional" ${it?.required === false ? 'checked' : ''} ${canEditAll ? '' : 'disabled'}> 非必测</label>
                    </div>
                </div>
            </div>

            <div class="am-editor-section">
                <div class="am-editor-section-title">参与人员</div>
                <div class="form-group">
                    <label>选择参与人员 <span class="required">*</span></label>
                    <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap;">
                        <input class="form-input" type="text" readonly value="已选择 ${selectedCount} 人">
                        <button class="btn btn-outline btn-sm" type="button" id="am-settings-people-open" ${canEditPeople ? '' : 'disabled'}>选择</button>
                    </div>
                </div>
            </div>

            <div class="am-editor-section">
                <div class="am-editor-section-title">发布范围</div>
                <div class="form-group">
                    <label>范围版本 / 快照版本</label>
                    <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap;">
                        <input class="form-input" type="text" readonly value="${lockedScopeVersion > 0 ? `已锁定范围版本：v${lockedScopeVersion}` : '未锁定范围版本'}">
                        <button class="btn btn-outline btn-sm" type="button" id="am-settings-scope-open">查看</button>
                    </div>
                </div>
            </div>

            <div class="am-editor-section">
                <div class="am-editor-section-title">时间与次数</div>
                <div class="form-group">
                    <label>开始时间 <span class="required">*</span></label>
                    <input type="datetime-local" class="form-input" id="am-settings-start-at" value="${toLocalInputValue(it?.startAt)}" ${canEditAll ? '' : 'disabled'}>
                </div>
                <div class="form-group">
                    <label>结束时间 <span class="required">*</span></label>
                    <input type="datetime-local" class="form-input" id="am-settings-end-at" value="${toLocalInputValue(it?.endAt)}" ${canEditEndAt ? '' : 'disabled'}>
                </div>
                <div class="form-group">
                    <label>答题时长（分钟） <span class="required">*</span></label>
                    <input type="number" class="form-input" id="am-settings-duration-min" value="${durationMin}" min="1" max="300" ${canEditAll ? '' : 'disabled'}>
                </div>
                ${isPersonality ? '' : `
                    <div class="form-group">
                        <label>及格分数线（%） <span class="required">*</span></label>
                        <input type="number" class="form-input" id="am-settings-pass-percent" value="${passPercent}" min="0" max="100" ${canEditAll ? '' : 'disabled'}>
                    </div>
                `}
                <div class="form-group">
                    <label>最大作答次数</label>
                    <input type="number" class="form-input" id="am-settings-max-attempts" value="${maxAttempts}" min="1" max="5" ${canEditAll ? '' : 'disabled'}>
                </div>
                ${maxAttempts > 1 ? `
                    <div class="form-group">
                        <label>取分规则 <span class="required">*</span></label>
                        <div class="radio-group" style="flex-direction:row;align-items:center;gap:18px;flex-wrap:wrap;">
                            <label class="radio-label"><input type="radio" name="am-settings-score-rule" value="best" ${scoreRule === 'best' ? 'checked' : ''} ${canEditAll ? '' : 'disabled'}> 最高分</label>
                            <label class="radio-label"><input type="radio" name="am-settings-score-rule" value="lowest" ${scoreRule === 'lowest' ? 'checked' : ''} ${canEditAll ? '' : 'disabled'}> 最低分</label>
                            <label class="radio-label"><input type="radio" name="am-settings-score-rule" value="last" ${scoreRule === 'last' ? 'checked' : ''} ${canEditAll ? '' : 'disabled'}> 最后一次</label>
                            <label class="radio-label"><input type="radio" name="am-settings-score-rule" value="avg" ${scoreRule === 'avg' ? 'checked' : ''} ${canEditAll ? '' : 'disabled'}> 平均分</label>
                        </div>
                    </div>
                ` : `
                    <div class="form-group">
                        <label>取分规则</label>
                        <div style="color:rgba(17,17,17,.58);line-height:1.8;">最大作答次数=1，无需选择。</div>
                    </div>
                `}
                <div class="form-group">
                    <label>督促设置</label>
                    <div class="radio-group" style="flex-direction:column;align-items:flex-start;gap:10px;">
                        <label class="radio-label" style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
                            <input type="radio" name="am-settings-remind-mode" value="before_end" ${remindMode === 'before_end' ? 'checked' : ''} ${canEditRemind ? '' : 'disabled'}>
                            结束前
                            <input type="number" class="form-input" id="am-settings-remind-hours" value="${remindBeforeHours}" min="1" max="168" style="width:120px;" ${(canEditRemind && remindMode === 'before_end') ? '' : 'disabled'}>
                            小时发通知提醒未交学生
                        </label>
                        <label class="radio-label"><input type="radio" name="am-settings-remind-mode" value="none" ${remindMode === 'none' ? 'checked' : ''} ${canEditRemind ? '' : 'disabled'}> 不提醒</label>
                    </div>
                </div>
            </div>

            <div class="am-editor-section">
                <div class="am-editor-section-title"></div>
                <div class="form-group">
                    <label>查看测试成绩时间设置</label>
                    <div class="radio-group">
                        <label class="radio-label"><input type="radio" name="am-settings-view-policy" value="after_finish" ${viewPolicy === 'after_finish' ? 'checked' : ''} ${canEditAll ? '' : 'disabled'}> 考完即看</label>
                        <label class="radio-label"><input type="radio" name="am-settings-view-policy" value="after_publish" ${viewPolicy === 'after_publish' ? 'checked' : ''} ${canEditAll ? '' : 'disabled'}> 成绩公布后看</label>
                        <label class="radio-label"><input type="radio" name="am-settings-view-policy" value="never" ${viewPolicy === 'never' ? 'checked' : ''} ${canEditAll ? '' : 'disabled'}> 不允许看</label>
                    </div>
                </div>
            </div>

            ${it?.needMarking === true ? `
                <div class="am-editor-section">
                    <div class="am-editor-section-title">主观题阅卷</div>
                    <div class="form-group">
                        <label>阅卷时间设置 <span class="required">*</span></label>
                        <div class="radio-group" style="flex-direction:row;align-items:center;gap:18px;flex-wrap:wrap;">
                            <label class="radio-label"><input type="radio" name="am-settings-marking-time" value="after_end" ${markingTimeLimit === 'after_end' ? 'checked' : ''} ${canEditAll ? '' : 'disabled'}> 测评截止后立即开放阅卷</label>
                            <label class="radio-label"><input type="radio" name="am-settings-marking-time" value="anytime" ${markingTimeLimit === 'anytime' ? 'checked' : ''} ${canEditAll ? '' : 'disabled'}> 测评开始后可阅卷</label>
                        </div>
                    </div>
                    <div class="form-group">
                        <label>阅卷人 <span class="required">*</span></label>
                        <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap;">
                            <input class="form-input" type="text" readonly value="已选择 ${graderCount} 人">
                            <button class="btn btn-outline btn-sm" type="button" id="am-settings-grader-open" ${canEditAll ? '' : 'disabled'}>选择</button>
                        </div>
                    </div>
                </div>
            ` : ''}
        `;
    };

    const refreshParticipantsFromActive = async () => {
        const it = getItemById(activeId);
        if (!it) return;
        const aid = String(it?.id || '').trim();
        if (!aid) return;
        try {
            const params = new URLSearchParams();
            params.set('page', '1');
            params.set('pageSize', '200');
            if (participantsState.q) params.set('q', String(participantsState.q || ''));
            if (participantsState.status && participantsState.status !== 'all') params.set('status', String(participantsState.status));
            if (participantsState.sortKey) params.set('sortKey', String(participantsState.sortKey));
            if (participantsState.sortDir) params.set('sortDir', String(participantsState.sortDir));
            const resp = await apiRequest(`/api/assessments/${encodeURIComponent(aid)}/participants?${params.toString()}`);
            const items = Array.isArray(resp?.items) ? resp.items : [];
            participantsState.remoteItems = items;
        } catch {
            participantsState.remoteItems = [];
        }
        renderParticipants(it);
    };

    peopleFilterClass.addEventListener('change', () => {
        participantsState.className = peopleFilterClass.value || 'all';
        refreshParticipantsFromActive();
    });
    peopleFilterMajor.addEventListener('change', () => {
        participantsState.majorName = peopleFilterMajor.value || 'all';
        refreshParticipantsFromActive();
    });
    peopleFilterStatus.addEventListener('change', () => {
        participantsState.status = peopleFilterStatus.value || 'all';
        refreshParticipantsFromActive();
    });
    peopleSearchBtn.addEventListener('click', () => {
        participantsState.q = String(peopleSearchInput.value || '');
        refreshParticipantsFromActive();
    });
    peopleSearchInput.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') {
            participantsState.q = String(peopleSearchInput.value || '');
            refreshParticipantsFromActive();
        }
    });
    peopleResetBtn.addEventListener('click', () => {
        participantsState.className = 'all';
        participantsState.majorName = 'all';
        participantsState.status = 'all';
        participantsState.q = '';
        participantsState.sortKey = '';
        participantsState.sortDir = 'asc';
        refreshParticipantsFromActive();
    });
    participantsPanel.addEventListener('click', (e) => {
        const th = e.target.closest?.('[data-am-sort]');
        if (!th) return;
        const key = th.getAttribute('data-am-sort');
        if (!key) return;
        if (participantsState.sortKey !== key) {
            participantsState.sortKey = key;
            participantsState.sortDir = 'asc';
        } else {
            participantsState.sortDir = participantsState.sortDir === 'asc' ? 'desc' : 'asc';
        }
        refreshParticipantsFromActive();
    });

    const setBtnEnabled = (btn, enabled, title) => {
        if (!btn) return;
        btn.disabled = !enabled;
        btn.title = enabled ? '' : (title || '');
    };

    // 详情页修改同步到后端（去抖）：
    // - 设置项、参与人、阅卷教师等都属于测评定义的一部分
    // - 这里统一走 /api/assessments/upsert，保证“测评管理”可源头验收（刷新后仍一致）
    let pendingAssessmentSyncTimer = null;
    let pendingAssessmentSyncToken = 0;
    const syncAssessmentToBackend = async (it) => {
        if (!it || !it.id) return;
        const token = ++pendingAssessmentSyncToken;
        try {
            await apiRequest('/api/assessments/upsert', {
                method: 'POST',
                body: JSON.stringify({
                    id: it.id,
                    name: it.name,
                    type: it.type,
                    required: it.required === true,
                    scope: 'class',
                    status: it.runStatus || it.status,
                    testType: String(it?.content?.testType || ''),
                    testId: String(it?.content?.paperId || it?.content?.testId || ''),
                    testName: String(it?.content?.testName || ''),
                    startAt: it.startAt || '',
                    endAt: it.endAt || '',
                    needMarking: it.needMarking === true,
                    participants: it.people || [],
                    raw: it
                })
            });
            try {
                const rules = (Array.isArray(it._publishScopeRules) && it._publishScopeRules.length)
                    ? it._publishScopeRules
                    : buildPublishScopeRulesFromPeople(it.people);
                const key = scopeRulesKey(rules);
                if (key && String(it._publishScopeRulesKeyLastSynced || '') !== key) {
                    await apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}/publish-scope`, {
                        method: 'POST',
                        body: JSON.stringify({ rules })
                    });
                    it._publishScopeRulesKeyLastSynced = key;
                }
            } catch {
            }
            if (token === pendingAssessmentSyncToken) {
                await refreshAssessmentsFromBackend({ keepActive: true });
            }
        } catch {
        }
    };
    const scheduleAssessmentSync = (it) => {
        try { clearTimeout(pendingAssessmentSyncTimer); } catch { }
        pendingAssessmentSyncTimer = setTimeout(() => { syncAssessmentToBackend(it); }, 350);
    };

    const commitDetailUpdate = (it) => {
        if (!it) return;
        normalizeAssessmentItem(it);
        persist();
        renderList();
        renderDetail(it);
        scheduleAssessmentSync(it);
    };

    settingsPanel.addEventListener('click', async (e) => {
        const it = getItemById(activeId);
        if (!it) return;
        const mode = getDetailEditMode(it);
        const canEditAll = mode === 'not_started';
        const canEditSome = mode === 'in_progress';
        const canEditPeople = canEditAll;

        const scopeBtn = e.target.closest?.('#am-settings-scope-open');
        if (scopeBtn) {
            await openScopeModal(it);
            return;
        }

        const peopleBtn = e.target.closest?.('#am-settings-people-open');
        if (peopleBtn) {
            if (!canEditPeople) return;
            const current = new Set((Array.isArray(it.people) ? it.people : []).map(p => String(p.id || '')).filter(Boolean));
            await openOrgPeopleModal({
                initialSelected: current,
                disabledSelected: new Set(),
                onConfirm: (payload) => {
                    const selected = payload?.selectedIds instanceof Set ? payload.selectedIds : new Set();
                    const rules = Array.isArray(payload?.rules) ? payload.rules : [];
                    const prevById = new Map((Array.isArray(it.people) ? it.people : []).map(p => [String(p.id || ''), p]));
                    const next = Array.from(selected)
                        .map((id) => {
                            const prev = prevById.get(String(id));
                            if (prev) return prev;
                            const p = orgPeopleById.get(String(id));
                            if (!p) return null;
                            return { id: p.id, name: p.name, code: p.code, className: p.className, majorName: p.majorName, status: 'not_started' };
                        })
                        .filter(Boolean);
                    it.people = next;
                    if (rules.length) {
                        it._publishScopeRules = rules;
                        it._publishScopeRulesKey = scopeRulesKey(rules);
                    } else {
                        it._publishScopeRules = null;
                        it._publishScopeRulesKey = '';
                    }
                    participantsState.selectedIds = new Set();
                    commitDetailUpdate(it);
                }
            });
            return;
        }

        const graderBtn = e.target.closest?.('#am-settings-grader-open');
        if (graderBtn) {
            if (!canEditAll) return;
            const initial = new Set(Array.isArray(it.graders) ? it.graders.map(String) : []);
            await ensureGraderOrgTreeFromBackend();
            graderPicker.open({
                tree: buildGraderOrgTree(),
                initialSelected: initial,
                disabledSelected: new Set(),
                onConfirm: (selected) => {
                    it.graders = Array.from(selected);
                    commitDetailUpdate(it);
                }
            });
        }
    });

    settingsPanel.addEventListener('change', (e) => {
        const it = getItemById(activeId);
        if (!it) return;
        const t = e.target;
        if (!t) return;
        const mode = getDetailEditMode(it);
        const canEditAll = mode === 'not_started';
        const canEditSome = mode === 'in_progress';
        const canEditEndAt = canEditAll || canEditSome;
        const canEditRemind = canEditAll || canEditSome;

        if (t.id === 'am-settings-name-input') {
            if (!canEditAll) return;
            it.name = t.value || '';
            commitDetailUpdate(it);
            return;
        }
        if (t.name === 'am-settings-required') {
            if (!canEditAll) return;
            it.required = String(t.value || '') === 'required';
            commitDetailUpdate(it);
            return;
        }
        if (t.id === 'am-settings-start-at') {
            if (!canEditAll) return;
            it.startAt = fromLocalInputValue(t.value || '');
            commitDetailUpdate(it);
            return;
        }
        if (t.id === 'am-settings-end-at') {
            if (!canEditEndAt) return;
            it.endAt = fromLocalInputValue(t.value || '');
            commitDetailUpdate(it);
            return;
        }
        if (t.id === 'am-settings-duration-min') {
            if (!canEditAll) return;
            it.durationMin = t.value === '' ? '' : Number(t.value);
            commitDetailUpdate(it);
            return;
        }
        if (t.id === 'am-settings-pass-percent') {
            if (!canEditAll) return;
            it.passPercent = t.value === '' ? '' : Number(t.value);
            commitDetailUpdate(it);
            return;
        }
        if (t.id === 'am-settings-max-attempts') {
            if (!canEditAll) return;
            it.maxAttempts = t.value === '' ? '' : Number(t.value);
            commitDetailUpdate(it);
            return;
        }
        if (t.name === 'am-settings-score-rule') {
            if (!canEditAll) return;
            it.attemptStrategy = t.value || 'last';
            commitDetailUpdate(it);
            return;
        }
        if (t.name === 'am-settings-remind-mode') {
            if (!canEditRemind) return;
            it.remindMode = t.value || 'none';
            if (String(it.remindMode || 'none') !== 'before_end') it.remindBeforeHours = 0;
            else if (!Number.isFinite(Number(it.remindBeforeHours)) || Number(it.remindBeforeHours) <= 0) it.remindBeforeHours = 24;
            commitDetailUpdate(it);
            return;
        }
        if (t.id === 'am-settings-remind-hours') {
            if (!canEditRemind) return;
            it.remindBeforeHours = t.value === '' ? '' : Number(t.value);
            commitDetailUpdate(it);
            return;
        }
        if (t.name === 'am-settings-view-policy') {
            if (!canEditAll) return;
            it.viewPolicy = t.value || 'after_publish';
            commitDetailUpdate(it);
            return;
        }
        if (t.name === 'am-settings-marking-time') {
            if (!canEditAll) return;
            it.markingTimeLimit = t.value || 'after_end';
            commitDetailUpdate(it);
        }
    });

    const getVisiblePeople = (it) => {
        const people = Array.isArray(participantsState.remoteItems) ? participantsState.remoteItems.map(p => ({
            id: String(p?.userId ?? p?.id ?? '').trim(),
            name: String(p?.name || ''),
            code: String(p?.code || ''),
            className: String(p?.className || ''),
            majorName: String(p?.majorName || ''),
            status: String(p?.status || ''),
            score: p?.score == null ? null : Number(p.score),
            submittedAt: p?.submittedAt || null,
            attemptId: p?.attemptId == null ? null : Number(p.attemptId)
        })).filter(p => p.id) : [];
        const q = String(participantsState.q || '').trim();
        return people.filter(p => {
            if (participantsState.className !== 'all' && String(p.className || '') !== participantsState.className) return false;
            if (participantsState.majorName !== 'all' && String(p.majorName || '') !== participantsState.majorName) return false;
            const uiStatus = getPeopleUiStatus(it, p);
            if (participantsState.status !== 'all' && uiStatus !== participantsState.status) return false;
            if (q) {
                const hay = `${p.name || ''}${p.code || ''}${p.className || ''}${p.majorName || ''}`;
                if (!hay.includes(q)) return false;
            }
            return true;
        });
    };

    const getQuestionsForAnswerExport = (it) => {
        if (resultsQuestionState.loadedForId === String(it?.id || '') && Array.isArray(resultsQuestionState.questions) && resultsQuestionState.questions.length) {
            return resultsQuestionState.questions.map(q => ({ ...q, no: Number(q.no || 0) || 0 }));
        }
        try {
            const raw = sessionStorage.getItem('paperLibraryPaperMap');
            const map = raw ? JSON.parse(raw) : null;
            const paperId = String(it?.content?.paperId || it?.content?.testId || it?.contentId || '').trim();
            const paper = map && paperId ? map[paperId] : null;
            const qs = Array.isArray(paper?.questions) ? paper.questions : [];
            if (qs.length) return qs.map((q, idx) => ({ ...q, no: idx + 1, id: String(q?.id || `q${idx + 1}`) }));
        } catch {
        }
        const seed = hashNum(`${it?.id || ''}|${it?.type || ''}|${it?.content?.paperId || it?.contentId || ''}|${it?.content?.testId || ''}`);
        const pick = (arr, i) => arr[i % arr.length];
        const diff = ['简单', '中等', '困难'];
        const abilitiesPool = ['问题分析', '方案设计', '安全意识', '沟通表达', '代码规范', '数据处理'];
        const pickAbilities = (n, s) => {
            const res = [];
            for (let i = 0; i < n; i += 1) res.push(pick(abilitiesPool, (s + i * 3) % abilitiesPool.length));
            return Array.from(new Set(res));
        };
        const topics = ['网络安全基础', '数据分析基础', 'Web 前端', '数据库设计', 'Python 基础', 'Linux 运维', '职业素养'];
        const t = pick(topics, seed % topics.length);
        const options = [
            { k: 'A', t: `强化输入校验与边界检查（${t}）` },
            { k: 'B', t: `忽略异常并继续执行以提升吞吐（${t}）` },
            { k: 'C', t: `建立监控告警与指标看板（${t}）` },
            { k: 'D', t: `仅在出现事故后再补齐流程（${t}）` }
        ];
        const qs = [
            { id: 'q1', type: 'single', score: 5, difficulty: pick(diff, (seed >>> 2) % diff.length), abilities: pickAbilities(2, seed), source: '系统', stem: `关于「${t}」的描述，以下哪项是正确的？`, options, answer: 'A', explain: '选择符合规范与最佳实践的选项。' },
            { id: 'q2', type: 'judge', score: 5, difficulty: pick(diff, (seed >>> 3) % diff.length), abilities: pickAbilities(1, seed >>> 3), source: '系统', stem: `【判断】在实际项目中，所有输入都可以默认可信。`, answer: '错误', explain: '所有外部输入都应被视为不可信，需校验与防护。' },
            { id: 'q3', type: 'multi', score: 10, difficulty: pick(diff, (seed >>> 4) % diff.length), abilities: pickAbilities(2, seed >>> 4), source: '系统', stem: `【多选】下列哪些做法有助于提升「${t}」的质量？`, options, answer: 'A,C', explain: '选择能提升质量与可观测性的做法。' },
            { id: 'q4', type: 'blank', score: 10, difficulty: pick(diff, (seed >>> 5) % diff.length), abilities: pickAbilities(1, seed >>> 5), source: '系统', stem: `【填空】请写出一个你熟悉的「${t}」相关关键指标/概念（1 个即可）。`, answer: '可用性', explain: '示例：可用性/延迟/吞吐/错误率/覆盖率等。' },
            { id: 'q5', type: 'essay', score: 20, difficulty: pick(diff, (seed >>> 6) % diff.length), abilities: pickAbilities(3, seed >>> 6), source: '系统', stem: `【问答】请结合场景说明你会如何完成「${t}」相关任务，并给出关键步骤。`, answer: '参考要点：明确目标与约束、拆解步骤、关键指标、风险与验证方案。', explain: '评分关注：结构化表达、关键步骤完整性、验证可行性。', rubric: '结构与条理、关键点覆盖、可执行性、表达质量' },
            { id: 'q6', type: 'essay', score: 20, difficulty: pick(diff, (seed >>> 7) % diff.length), abilities: pickAbilities(2, seed >>> 7), source: '系统', stem: `【问答】请说明你的方案如何验证正确性，并如何做复盘改进。`, answer: '参考要点：验证维度、用例设计、监控与回归、复盘记录与改进闭环。', explain: '评分关注：验证覆盖、复盘闭环、可执行性。', rubric: '验证覆盖、复盘闭环、可执行性' },
            { id: 'q7', type: 'material', score: 30, difficulty: pick(diff, (seed >>> 8) % diff.length), abilities: pickAbilities(3, seed >>> 8), source: '系统', materialText: `材料：某系统在高峰期出现响应变慢与错误率上升。请结合监控数据与日志分析思路，给出定位步骤与改进方案。`, stem: `【材料题】给定一段业务材料，请提取关键信息并输出分析结论与理由（不少于 80 字）。`, answer: '参考要点：关键现象、可能原因假设、验证路径、改进措施与风险控制。', explain: '评分关注：信息提取、逻辑链条、方案合理性。' }
        ];
        return qs.map((q, idx) => ({ ...q, no: idx + 1 }));
    };

    const buildDemoAnswerValue = (it, person, q) => {
        const s = hashNum(`${it?.id || ''}|${q?.id || ''}|${person?.id || ''}`);
        const type = String(q?.type || '');
        if (type === 'single') {
            const keys = (q.options || []).map(o => String(o.k || o.label || '')).filter(Boolean);
            const pickKey = keys[s % keys.length] || 'A';
            return pickKey;
        }
        if (type === 'multi') {
            const keys = (q.options || []).map(o => String(o.k || o.label || '')).filter(Boolean);
            const a = keys[s % keys.length] || 'A';
            const b = keys[(s >>> 3) % keys.length] || 'C';
            return Array.from(new Set([a, b])).sort().join(',');
        }
        if (type === 'judge') return s % 2 === 0 ? '正确' : '错误';
        if (type === 'blank') {
            const pool = ['可用性', '延迟', '吞吐', '错误率', '覆盖率'];
            return pool[s % pool.length] || '可用性';
        }
        const stem = String(q?.stem || '').replace(/\s+/g, ' ').trim();
        return `作答要点：${stem.slice(0, 18)}...`;
    };

    const computeDemoScore = (it, q, value) => {
        const type = String(q?.type || '');
        const max = Number(q?.score || 0);
        if (type === 'single' || type === 'judge' || type === 'blank' || type === 'multi') {
            try {
                return window.ScoringEngine?.scoreObjectiveQuestion?.(q, value) || 0;
            } catch {
                return 0;
            }
        }
        const got = String(value || '').trim();
        const s = hashNum(`${it?.id || ''}|${q?.id || ''}|${got}`) % 1000;
        const pct = 0.45 + (s / 1000) * 0.5;
        return Math.max(0, Math.min(max, Math.round(max * pct)));
    };

    const exportPeopleAnswerRecords = (it, people, filenameBase) => {
        const qs = getQuestionsForAnswerExport(it);
        const rows = [];
        people.forEach(p => {
            qs.forEach(q => {
                const ans = buildDemoAnswerValue(it, p, q);
                const score = computeDemoScore(it, q, ans);
                const stem = String(q?.stem || '');
                const materialText = String(q?.materialText || '');
                const questionText = (materialText ? `${materialText}\n\n` : '') + stem;
                const abilityText = Array.isArray(q?.abilities) ? q.abilities.map(String).filter(Boolean).join('、') : '';
                const materialRefs = Array.isArray(q?.materials) ? q.materials.map(m => `${m?.course || ''}${m?.course ? '·' : ''}${m?.name || ''}`).filter(s => s.trim()).join('、') : '';
                rows.push([
                    String(p?.name || ''),
                    String(p?.code || ''),
                    String(p?.className || ''),
                    String(p?.majorName || ''),
                    String(q?.no || ''),
                    String(q?.type || ''),
                    questionText,
                    abilityText,
                    materialRefs,
                    String(q?.score ?? ''),
                    String(q?.answer ?? ''),
                    String(ans ?? ''),
                    String(score ?? '')
                ]);
            });
        });
        const safeName = String(filenameBase || '作答记录').replace(/[\\/:*?"<>|]/g, '_');
        downloadExcel(`${safeName}.xls`, ['姓名', '学号', '班级', '专业', '题号', '题型', '题目内容', '能力点关联', '素材关联', '题目分值', '正确答案', '作答内容', '得分'], rows);
    };

    const exportPeopleAnswerRecordsFromBackend = async (it, people, filenameBase) => {
        // 从后端 attempt/阅卷记录导出作答数据（避免继续使用原型演示数据）。
        // 导出字段：
        // - 题目内容：材料题会拼接 materialText + stem
        // - 能力点关联：优先使用 markingPaper 的 tagName/abilityId/tagId；若不存在则尝试从 paper 的 tags 中提取
        // - 素材关联：从 paper（/api/papers/{paperId}）中读取 materials 列表并按题目 id 映射
        const aid = String(it?.id || '').trim();
        if (!aid) throw new Error('缺少测评ID');

        const paperId = String(it?.content?.paperId || it?.content?.testId || '').trim();

        const [markingPaper, paper] = await Promise.all([
            (async () => {
                if (it?.tmPaper) return it.tmPaper;
                return apiRequest(`/api/assessments/${encodeURIComponent(aid)}/paper`);
            })(),
            (async () => {
                if (!paperId) return null;
                try {
                    return await apiRequest(`/api/papers/${encodeURIComponent(paperId)}`);
                } catch {
                    return null;
                }
            })()
        ]);

        const questions = Array.isArray(markingPaper?.questions) ? markingPaper.questions : [];
        if (!questions.length) throw new Error('未获取到题目');

        const buildMaterialsMap = (paperObj) => {
            const map = {};
            const qs = Array.isArray(paperObj?.questions) ? paperObj.questions : [];
            const walk = (q) => {
                if (!q) return;
                const type = String(q?.type || '');
                if (type === 'material') {
                    const subs = Array.isArray(q?.subQuestions) ? q.subQuestions : [];
                    subs.forEach(walk);
                }
                const qid = String(q?.id || '').trim();
                if (!qid) return;
                const mats = Array.isArray(q?.materials) ? q.materials : [];
                map[qid] = mats;
            };
            qs.forEach(walk);
            return map;
        };

        const buildAbilityMap = (paperObj) => {
            const map = {};
            const qs = Array.isArray(paperObj?.questions) ? paperObj.questions : [];
            const walk = (q) => {
                if (!q) return;
                const type = String(q?.type || '');
                if (type === 'material') {
                    const subs = Array.isArray(q?.subQuestions) ? q.subQuestions : [];
                    subs.forEach(walk);
                }
                const qid = String(q?.id || '').trim();
                if (!qid) return;
                const tags = Array.isArray(q?.tags) ? q.tags : [];
                const tag = tags[0] || null;
                const tagId = String(q?.tagId || tag?.id || '').trim();
                const tagName = String(q?.tagName || tag?.name || '').trim();
                if (tagId || tagName) {
                    map[qid] = { tagId, tagName };
                }
            };
            qs.forEach(walk);
            return map;
        };

        const materialsMap = paper ? buildMaterialsMap(paper) : {};
        const abilityMap = paper ? buildAbilityMap(paper) : {};

        const rows = [];
        for (const p of (people || [])) {
            const uid = String(p?.id || '').trim();
            if (!uid) continue;

            const list = await apiRequest(`/api/assessments/${encodeURIComponent(aid)}/attempts?userId=${encodeURIComponent(uid)}`);
            const attempt = Array.isArray(list) && list.length ? list[0] : null;
            if (!attempt?.attemptId) continue;

            const detail = await apiRequest(`/api/assessments/${encodeURIComponent(aid)}/attempts/${encodeURIComponent(String(attempt.attemptId))}`);
            const respArr = Array.isArray(detail?.responses) ? detail.responses : [];
            const respMap = {};
            respArr.forEach(r => {
                const qid = String(r?.questionId || '').trim();
                if (!qid) return;
                respMap[qid] = r?.value == null ? '' : String(r.value);
            });

            const markingScores = (detail?.markingScores && typeof detail.markingScores === 'object') ? detail.markingScores : {};

            ensureMetrics(p);
            questions.forEach((q, idx) => {
                const qid = String(q?.id || '').trim();
                if (!qid) return;
                const type = String(q?.type || '');
                const max = Number(q?.score || 0);
                const ans = respMap[qid] ?? '';
                const stem = String(q?.stem || '');
                const materialText = String(q?.materialText || '');
                const questionText = (materialText ? `${materialText}\n\n` : '') + stem;

                const tagName = String(q?.tagName || '').trim();
                const tagId = String(q?.tagId || '').trim();
                const abilityId = String(q?.abilityId || '').trim();
                const fallbackTag = abilityMap[qid] || null;
                const linkName = tagName || fallbackTag?.tagName || '';
                const linkId = abilityId || tagId || fallbackTag?.tagId || '';
                const abilityText = (linkName || linkId) ? `${linkName}${linkId ? `(${linkId})` : ''}` : '';

                const mats = materialsMap[qid] || [];
                const materialRefs = Array.isArray(mats)
                    ? mats.map(m => `${m?.course || ''}${m?.course ? '·' : ''}${m?.name || ''}`).filter(s => String(s || '').trim()).join('、')
                    : '';

                let score = '';
                const isObj = ['single', 'multi', 'judge', 'blank'].includes(type);
                if (isObj) {
                    try {
                        window.ScoringEngine?.normalizeQuestionSchemaInPlace?.(q);
                        const v = window.ScoringEngine?.scoreObjectiveQuestion?.(q, ans);
                        score = (v == null || Number.isNaN(Number(v))) ? '' : String(v);
                    } catch {
                        score = '';
                    }
                } else if (Object.prototype.hasOwnProperty.call(markingScores, qid)) {
                    const v = Number(markingScores[qid]);
                    score = Number.isFinite(v) ? String(v) : '';
                }

                const answerDisplay = window.ScoringEngine?.getQuestionAnswerDisplay?.(q) || (q?.answer == null ? '' : String(q.answer));
                rows.push([
                    String(p?.name || ''),
                    String(p?.code || ''),
                    String(p?.className || ''),
                    String(p?.majorName || ''),
                    String(idx + 1),
                    type,
                    questionText,
                    abilityText,
                    materialRefs,
                    String(max || ''),
                    String(answerDisplay || ''),
                    String(ans || ''),
                    score
                ]);
            });
        }

        if (!rows.length) throw new Error('暂无可导出的作答记录');
        const safeName = String(filenameBase || '作答记录').replace(/[\\/:*?"<>|]/g, '_');
        downloadExcel(`${safeName}.xls`, ['姓名', '学号', '班级', '专业', '题号', '题型', '题目内容', '能力点关联', '素材关联', '题目分值', '正确答案', '作答内容', '得分'], rows);
    };

    const openPersonRecordPage = (it, personId) => {
        const aid = String(it?.id || activeId || '').trim();
        const pid = String(personId || '').trim();
        const url = `am-person-record.html?assessmentId=${encodeURIComponent(aid)}&personId=${encodeURIComponent(pid)}`;
        window.location.href = url;
    };

    peopleSelectAll.addEventListener('change', () => {
        const it = getItemById(activeId);
        if (!it) return;
        const rows = getVisiblePeople(it);
        const checked = Boolean(peopleSelectAll.checked);
        rows.forEach(p => {
            const id = String(p.id || '');
            if (!id) return;
            if (checked) participantsState.selectedIds.add(id);
            else participantsState.selectedIds.delete(id);
        });
        renderParticipants(it);
        refreshDetailButtons(it);
    });

    participantsPanel.addEventListener('change', (e) => {
        const cb = e.target;
        if (!(cb instanceof HTMLInputElement)) return;
        if (cb.getAttribute('data-am-person-select') !== '1') return;
        const id = String(cb.getAttribute('data-am-person-id') || '');
        if (!id) return;
        if (cb.checked) participantsState.selectedIds.add(id);
        else participantsState.selectedIds.delete(id);
        const it = getItemById(activeId);
        if (!it) return;
        renderParticipants(it);
        refreshDetailButtons(it);
    });

    participantsPanel.addEventListener('click', (e) => {
        const btn = e.target.closest?.('[data-am-person-action="remind"]');
        if (btn) {
            const it = getItemById(activeId);
            if (!it) return;
            const id = String(btn.getAttribute('data-am-person-id') || '');
            const p = getVisiblePeople(it).find(x => String(x.id) === id);
            if (!p) return;
            if (getPeopleUiStatus(it, p) !== 'unfinished') return;
            apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}/remind`, {
                method: 'POST',
                body: JSON.stringify({ userIds: [String(p.id)] })
            }).then((resp) => {
                const n = Number(resp?.remindedCount ?? 0) || 0;
                toast(`已提醒 ${String(p.name || '')}（${n} 人）`, 'success');
            }).catch((e2) => {
                toast(e2?.message || '提醒失败', 'error');
            });
            return;
        }

        const viewBtn = e.target.closest?.('[data-am-person-action="view"]');
        if (viewBtn) {
            const it = getItemById(activeId);
            if (!it) return;
            const id = String(viewBtn.getAttribute('data-am-person-id') || '');
            if (!id) return;
            openPersonRecordPage(it, id);
            return;
        }

        const exportBtn = e.target.closest?.('[data-am-person-action="export"]');
        if (exportBtn) {
            const it = getItemById(activeId);
            if (!it) return;
            const id = String(exportBtn.getAttribute('data-am-person-id') || '');
            if (!id) return;
            const p = getVisiblePeople(it).find(x => String(x.id) === id);
            if (!p) return;
            exportPeopleAnswerRecordsFromBackend(it, [p], `${String(it?.name || '测评')}-${String(p?.name || '考生')}-作答记录`)
                .catch((e2) => {
                    toast(`后端导出失败，已使用演示导出：${e2?.message || e2}`, 'warning');
                    exportPeopleAnswerRecords(it, [p], `${String(it?.name || '测评')}-${String(p?.name || '考生')}-作答记录`);
                });
        }
    });

    addPeopleBtn.addEventListener('click', async () => {
        const it = getItemById(activeId);
        if (!it) return;
        const st = String(it?.status || '');
        const allowInvite = st === 'in_progress' || st === 'not_started';
        if (!allowInvite) {
            toast('仅未开始/进行中可新增邀请', 'warning');
            return;
        }
        try {
            const aid = String(it?.id || '').trim();
            if (!aid) return;
            const disabledIds = await apiRequest(`/api/assessments/${encodeURIComponent(aid)}/participant-ids`);
            const disabled = new Set(Array.isArray(disabledIds) ? disabledIds.map(String) : []);
            await openOrgPeopleModal({
                initialSelected: new Set(),
                disabledSelected: disabled,
                onConfirm: async (payload) => {
                    const selected = payload?.selectedIds instanceof Set ? payload.selectedIds : new Set();
                    const toAdd = Array.from(selected).map(String).filter(id => id && !disabled.has(id));
                    if (!toAdd.length) {
                        toast('未选择新增人员', 'warning');
                        return;
                    }
                    await apiRequest(`/api/assessments/${encodeURIComponent(aid)}/invite`, {
                        method: 'POST',
                        body: JSON.stringify({ userIds: toAdd })
                    });
                    toast(`已新增邀请 ${toAdd.length} 人`, 'success');
                    participantsState.selectedIds = new Set();
                    await refreshParticipantsFromActive();
                }
            });
        } catch (e) {
            toast(e?.message || '新增邀请失败', 'error');
        }
    });

    remindBatchBtn.addEventListener('click', () => {
        const it = getItemById(activeId);
        if (!it) return;
        const people = getVisiblePeople(it);
        const targets = people.filter(p => participantsState.selectedIds.has(String(p.id || '')) && getPeopleUiStatus(it, p) === 'unfinished');
        if (!targets.length) {
            toast('请选择未完成考生', 'warning');
            return;
        }
        apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}/remind`, {
            method: 'POST',
            body: JSON.stringify({ userIds: targets.map(x => String(x.id || '')).filter(Boolean) })
        }).then((resp) => {
            const n = Number(resp?.remindedCount ?? 0) || targets.length;
            toast(`已批量提醒 ${n} 人`, 'success');
        }).catch((e2) => {
            toast(e2?.message || '批量提醒失败', 'error');
        });
    });

    exportBatchBtn.addEventListener('click', () => {
        const it = getItemById(activeId);
        if (!it) return;
        const people = getVisiblePeople(it);
        const targets = people.filter(p => participantsState.selectedIds.has(String(p.id || '')) && getPeopleUiStatus(it, p) !== 'unfinished');
        if (!targets.length) {
            toast('请选择已提交考生', 'warning');
            return;
        }
        exportPeopleAnswerRecordsFromBackend(it, targets, `${String(it?.name || '测评')}-批量作答记录`)
            .catch((e2) => {
                toast(`后端导出失败，已使用演示导出：${e2?.message || e2}`, 'warning');
                exportPeopleAnswerRecords(it, targets, `${String(it?.name || '测评')}-批量作答记录`);
            });
    });

    const refreshDetailButtons = (it) => {
        const st = String(it?.status || '');
        const allowInvite = st === 'in_progress' || st === 'not_started';
        const hasRemindable = getVisiblePeople(it).some(p => getPeopleUiStatus(it, p) === 'unfinished');
        setBtnEnabled(addPeopleBtn, allowInvite, '仅进行中可新增邀请');
        const selectedHasRemindable = getVisiblePeople(it).some(p => participantsState.selectedIds.has(String(p.id || '')) && getPeopleUiStatus(it, p) === 'unfinished');
        setBtnEnabled(remindBatchBtn, st !== 'draft' && hasRemindable && selectedHasRemindable, '请选择未完成考生');

        const runStatus = String(it?.runStatus || it?.status || '');
        const scoreStatus = String(it?.scoreStatus || 'unpublished');
        const showPublish = runStatus === 'ended' && scoreStatus === 'unpublished';
        const showWithdraw = scoreStatus === 'published';
        const canPublish = showPublish && canPublishScore(it);
        if (detailPublishScoreBtn) {
            detailPublishScoreBtn.style.display = showPublish ? '' : 'none';
            detailPublishScoreBtn.disabled = !canPublish;
            detailPublishScoreBtn.title = canPublish ? '' : '未满足发布条件';
        }
        if (detailWithdrawScoreBtn) {
            detailWithdrawScoreBtn.style.display = showWithdraw ? '' : 'none';
            detailWithdrawScoreBtn.disabled = false;
            detailWithdrawScoreBtn.title = '';
        }

        // “更像产品”的测评生命周期按钮：
        // - draft：可发布、可复制
        // - not_started：可开始（手动开始）
        // - in_progress：可结束
        // - ended：可复制（复用配置再发起一次）
        if (detailCloneBtn) {
            detailCloneBtn.style.display = '';
            detailCloneBtn.disabled = false;
            detailCloneBtn.title = '';
        }
        const canPublishAssessment = runStatus === 'draft';
        const canStart = runStatus === 'not_started';
        const canEnd = runStatus === 'in_progress' || runStatus === 'marking';
        if (detailPublishBtn) {
            detailPublishBtn.style.display = canPublishAssessment ? '' : 'none';
            detailPublishBtn.disabled = false;
            detailPublishBtn.title = '';
        }
        if (detailStartBtn) {
            detailStartBtn.style.display = canStart ? '' : 'none';
            detailStartBtn.disabled = false;
            detailStartBtn.title = '';
        }
        if (detailEndBtn) {
            detailEndBtn.style.display = canEnd ? '' : 'none';
            detailEndBtn.disabled = false;
            detailEndBtn.title = '';
        }
    };

    const getPaperTotalScoreByItem = (it) => {
        try {
            const raw = sessionStorage.getItem('paperLibraryPaperMap');
            if (!raw) return null;
            const map = JSON.parse(raw);
            const paperId = String(it?.content?.paperId || it?.content?.testId || it?.contentId || '').trim();
            if (!paperId) return null;
            const paper = map && map[paperId];
            const qs = Array.isArray(paper?.questions) ? paper.questions : [];
            if (!qs.length) return null;
            const scorable = [];
            qs.forEach(q => {
                if (!q) return;
                if (q.type === 'material') {
                    (Array.isArray(q.subQuestions) ? q.subQuestions : []).forEach(sq => { if (sq) scorable.push(sq); });
                    return;
                }
                scorable.push(q);
            });
            const totalScore = scorable.reduce((s, q) => s + (Number(q?.score) || 0), 0);
            const v = Math.round(totalScore * 10) / 10;
            return Number.isFinite(v) ? v : null;
        } catch {
            return null;
        }
    };

    const renderDetail = (it) => {
        if (!it) return;
        normalizeAssessmentItem(it);
        const showTotalScore = String(it?.type || '') !== 'personality';
        const totalScore = getPaperTotalScoreByItem(it);
        const totalScoreValue = totalScore == null ? 100 : totalScore;
        if (detailTitle) {
            detailTitle.textContent = '';
            const row = document.createElement('div');
            row.className = 'am-detail-title-row';
            const left = document.createElement('span');
            left.className = 'am-detail-title-text';
            left.textContent = `测评项目详情 · ${String(it.name || '')}`;
            row.appendChild(left);
            if (showTotalScore) {
                const chip = document.createElement('span');
                chip.className = 'am-detail-total-score';
                const b = document.createElement('b');
                b.textContent = String(totalScoreValue);
                chip.append('试卷总分 ', b);
                row.appendChild(chip);
            }
            detailTitle.appendChild(row);
        }
        if (detailMeta) {
            detailMeta.textContent = '';
            detailMeta.style.display = 'none';
        }
        if (detailTab === 'settings') renderSettings(it);
        if (detailTab === 'participants') renderParticipants(it);
        if (detailTab === 'results') renderResults(it);
        refreshDetailButtons(it);
    };

    const showDetail = (id) => {
        const it = getItemById(id);
        if (!it) return;
        activeId = it.id;
        listPanel.classList.add('hidden');
        editorPanel.classList.add('hidden');
        detailPanel.classList.remove('hidden');
        setTab('settings');
        renderDetail(it);

        // 进入详情时从后端拉取一次最新数据：
        // - 避免本地缓存与后端不一致
        // - 保证“测评管理”详情页可源头验收（刷新后仍一致）
        apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}`)
            .then((remote) => {
                if (!remote) return;
                const next = normalizeAssessmentItem(remote);
                updateAssessment(String(it.id), () => next);
                if (String(activeId || '') === String(it.id)) renderDetail(next);
            })
            .catch(() => {});
    };

    const showEditor = () => {
        listPanel.classList.add('hidden');
        detailPanel.classList.add('hidden');
        editorPanel.classList.remove('hidden');
    };

    const resetEditor = (type) => {
        editor = {
            type: String(type || ''),
            contentId: '',
            name: '',
            required: null,
            selectedPeople: new Set(),
            selectedScopeRules: [],
            startAt: '',
            endAt: '',
            maxAttempts: 1,
            attemptStrategy: 'last',
            viewPolicy: 'after_publish',
            questionOrder: 'fixed',
            optionOrder: 'fixed',
            passPercent: 60,
            durationMin: 15,
            minAnswerMin: 0,
            lateEnabled: false,
            lateForbidMin: 10,
            remindMode: 'none',
            remindBeforeHours: 24,
            blankScoringMode: 'subjective',
            blankMatchMode: 'exact',
            blankSmartIgnoreCase: true,
            blankSmartIgnoreSymbol: false,
            markingTimeLimit: 'after_end',
            markingMode: 'manual',
            graders: new Set(),
            advancedOpen: false
        };
    };

    const renderEditor = () => {
        if (!editor) return;
        const type = editor.type;
        const maxA = Number(editor.maxAttempts || 1) || 1;

        const typeChosen = type === 'personality' || type === 'job' || type === 'regular';
        if (editorTitle) editorTitle.textContent = typeChosen ? `新建测评 · 编辑（${typeLabel(type)}）` : '新建测评 · 编辑';
        if (editorMeta) editorMeta.textContent = '';

        const jobPapersFallback = [
            { id: 'paper-job-009', name: '岗位胜任力评估卷', status: 'published' },
            { id: 'paper-job-013', name: '岗位技能测评卷-数据分析', status: 'published' },
            { id: 'paper-job-021', name: '岗位技能测评卷-网络安全', status: 'published' }
        ];
        const regularPapersFallback = [
            { id: 'paper-regular-002', name: '期末测评卷', status: 'published' },
            { id: 'paper-regular-007', name: '专项训练卷 - Python 基础', status: 'published' },
            { id: 'paper-regular-011', name: '常规测评卷-综合能力', status: 'published' }
        ];
        const jobPapers = paperOptionsLoaded && paperOptionsJob.length ? paperOptionsJob : jobPapersFallback;
        const regularPapers = paperOptionsLoaded && paperOptionsRegular.length ? paperOptionsRegular : regularPapersFallback;
        const contentOptions = type === 'job' ? jobPapers : regularPapers;
        const contentLabel = type === 'job' ? '选择岗位测评试卷' : '选择常规试卷';

        const selectedCount = editor.selectedPeople.size;
        const isSubjective = type !== 'personality';
        const graderCount = editor.graders instanceof Set ? editor.graders.size : 0;
        const passPercent = Number.isFinite(Number(editor.passPercent)) ? Number(editor.passPercent) : 60;
        const durationMin = Number.isFinite(Number(editor.durationMin)) ? Number(editor.durationMin) : 15;
        const lateEnabled = editor.lateEnabled === true;
        const lateForbidMin = Number.isFinite(Number(editor.lateForbidMin)) ? Number(editor.lateForbidMin) : 10;
        const scoreRule = String(editor.attemptStrategy || '');
        const remindMode = String(editor.remindMode || 'none');
        const remindBeforeHours = Number.isFinite(Number(editor.remindBeforeHours)) ? Number(editor.remindBeforeHours) : 24;
        const blankScoringMode = String(editor.blankScoringMode || 'subjective');
        const blankMatchMode = String(editor.blankMatchMode || 'exact');
        const blankSmartIgnoreCase = editor.blankSmartIgnoreCase === true;
        const blankSmartIgnoreSymbol = editor.blankSmartIgnoreSymbol === true;
        const markingTimeLimit = String(editor.markingTimeLimit || 'after_end');

        const typeSelectSection = `
            <div class="am-editor-section">
                <div class="am-editor-section-title">选择类型</div>
                <div class="form-group">
                    <label>测评类型 <span class="required">*</span></label>
                    <div class="radio-group">
                        <label class="radio-label"><input type="radio" name="am-edit-type" value="personality" ${type === 'personality' ? 'checked' : ''}> 性格测评</label>
                        <label class="radio-label"><input type="radio" name="am-edit-type" value="job" ${type === 'job' ? 'checked' : ''}> 岗位技能测评</label>
                        <label class="radio-label"><input type="radio" name="am-edit-type" value="regular" ${type === 'regular' ? 'checked' : ''}> 常规测评</label>
                    </div>
                </div>
            </div>
        `;

        if (!typeChosen) {
            editorForm.innerHTML = `
                ${typeSelectSection}
                <div class="am-editor-section">
                    <div style="padding:4px 0 10px;color:rgba(17,17,17,.58);">请选择测评类型后继续配置。</div>
                </div>
            `;
            refreshEditorActions();
            return;
        }

        editorForm.innerHTML = `
            ${typeSelectSection}
            <div class="am-editor-section">
                <div class="am-editor-section-title"></div>
                ${type === 'personality'
                    ? `
                        <div class="form-group">
                            <label>性格测评内容</label>
                            <select class="form-select" disabled>
                                <option value="holland" selected>霍兰德职业兴趣测评</option>
                            </select>
                        </div>
                    `
                    : `
                        <div class="form-group">
                            <label>${contentLabel} <span class="required">*</span></label>
                            <select class="form-select" id="am-edit-content-select">
                                <option value="">请选择</option>
                                ${contentOptions.map(o => {
                                    const st = String(o?.status || '');
                                    const badge = st === 'published' ? '（已发布）' : '（草稿）';
                                    return `<option value="${o.id}" ${editor.contentId === o.id ? 'selected' : ''}>${o.name}${badge}</option>`;
                                }).join('')}
                            </select>
                        </div>
                    `}
            </div>

            <div class="am-editor-section">
                <div class="am-editor-section-title">基础信息</div>
                <div class="form-group">
                    <label>测评名称 <span class="required">*</span></label>
                    <input type="text" class="form-input" id="am-edit-name-input" value="${String(editor.name || '')}" placeholder="请输入测评名称">
                </div>
                <div class="form-group">
                    <label>任务属性 <span class="required">*</span></label>
                    <div class="radio-group">
                        <label class="radio-label"><input type="radio" name="am-edit-required" value="required" ${editor.required === true ? 'checked' : ''}> 必测</label>
                        <label class="radio-label"><input type="radio" name="am-edit-required" value="optional" ${editor.required === false ? 'checked' : ''}> 非必测</label>
                    </div>
                </div>
            </div>

            <div class="am-editor-section">
                <div class="am-editor-section-title"></div>
                <div class="form-group">
                    <label>选择参与人员 <span class="required">*</span></label>
                    <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap;">
                        <input class="form-input" type="text" readonly value="已选择 ${selectedCount} 人">
                        <button class="btn btn-outline btn-sm" type="button" id="am-edit-people-open">选择</button>
                    </div>
                </div>
            </div>

            <div class="am-editor-section">
                <div class="am-editor-section-title">时间与次数</div>
                <div class="form-group">
                    <label>开始时间 <span class="required">*</span></label>
                    <input type="datetime-local" class="form-input" id="am-edit-start-at" value="${String(editor.startAt || '')}">
                </div>
                <div class="form-group">
                    <label>结束时间 <span class="required">*</span></label>
                    <input type="datetime-local" class="form-input" id="am-edit-end-at" value="${String(editor.endAt || '')}">
                </div>
                <div class="form-group">
                    <label>答题时长（分钟） <span class="required">*</span></label>
                    <input type="number" class="form-input" id="am-edit-duration-min" value="${durationMin}" min="1" max="300">
                </div>
                ${type === 'personality' ? '' : `
                    <div class="form-group">
                        <label>及格分数线（%） <span class="required">*</span></label>
                        <input type="number" class="form-input" id="am-edit-pass-percent" value="${passPercent}" min="0" max="100">
                    </div>
                `}
                <div class="form-group">
                    <label>最大作答次数</label>
                    <input type="number" class="form-input" id="am-edit-max-attempts" value="${maxA}" min="1" max="5">
                </div>
                ${maxA > 1 ? `
                    <div class="form-group">
                        <label>取分规则 <span class="required">*</span></label>
                        <div class="radio-group" style="flex-direction:row;align-items:center;gap:18px;flex-wrap:wrap;">
                            <label class="radio-label"><input type="radio" name="am-edit-score-rule" value="best" ${scoreRule === 'best' ? 'checked' : ''}> 最高分</label>
                            <label class="radio-label"><input type="radio" name="am-edit-score-rule" value="lowest" ${scoreRule === 'lowest' ? 'checked' : ''}> 最低分</label>
                            <label class="radio-label"><input type="radio" name="am-edit-score-rule" value="last" ${scoreRule === 'last' ? 'checked' : ''}> 最后一次</label>
                            <label class="radio-label"><input type="radio" name="am-edit-score-rule" value="avg" ${scoreRule === 'avg' ? 'checked' : ''}> 平均分</label>
                        </div>
                    </div>
                ` : `
                    <div class="form-group">
                        <label>取分规则</label>
                        <div style="color:rgba(17,17,17,.58);line-height:1.8;">最大作答次数=1，无需选择。</div>
                    </div>
                `}
                <div class="form-group">
                    <label>督促设置</label>
                    <div class="radio-group" style="flex-direction:column;align-items:flex-start;gap:10px;">
                        <label class="radio-label" style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
                            <input type="radio" name="am-edit-remind-mode" value="before_end" ${remindMode === 'before_end' ? 'checked' : ''}>
                            结束前
                            <input type="number" class="form-input" id="am-edit-remind-hours" value="${remindBeforeHours}" min="1" max="168" style="width:120px;" ${remindMode === 'before_end' ? '' : 'disabled'}>
                            小时发通知提醒未交学生
                        </label>
                        <label class="radio-label"><input type="radio" name="am-edit-remind-mode" value="none" ${remindMode === 'none' ? 'checked' : ''}> 不提醒</label>
                    </div>
                </div>
            </div>

            <div class="am-editor-section">
                <div class="am-editor-section-title"></div>
                <div class="form-group">
                    <label>查看测试成绩时间设置</label>
                    <div class="radio-group">
                        <label class="radio-label"><input type="radio" name="am-edit-view-policy" value="after_finish" ${editor.viewPolicy === 'after_finish' ? 'checked' : ''}> 考完即看</label>
                        <label class="radio-label"><input type="radio" name="am-edit-view-policy" value="after_publish" ${editor.viewPolicy === 'after_publish' ? 'checked' : ''}> 成绩公布后看</label>
                        <label class="radio-label"><input type="radio" name="am-edit-view-policy" value="never" ${editor.viewPolicy === 'never' ? 'checked' : ''}> 不允许看</label>
                    </div>
                </div>
                <div class="am-advanced-card">
                    <div class="am-advanced-head" id="am-edit-advanced-toggle">
                        <div class="t">高级配置</div>
                        <div class="r"><i class="ri-arrow-${editor.advancedOpen ? 'down' : 'right'}-s-line"></i></div>
                    </div>
                    <div class="am-advanced-body ${editor.advancedOpen ? '' : 'hidden'}">
                        <div class="form-group">
                            <label>题目顺序</label>
                            <div class="radio-group">
                                <label class="radio-label"><input type="radio" name="am-edit-question-order" value="fixed" ${editor.questionOrder === 'fixed' ? 'checked' : ''}> 固定</label>
                                <label class="radio-label"><input type="radio" name="am-edit-question-order" value="shuffle" ${editor.questionOrder === 'shuffle' ? 'checked' : ''}> 打乱</label>
                            </div>
                        </div>
                        <div class="form-group">
                            <label>选项顺序</label>
                            <div class="radio-group">
                                <label class="radio-label"><input type="radio" name="am-edit-option-order" value="fixed" ${editor.optionOrder === 'fixed' ? 'checked' : ''}> 固定</label>
                                <label class="radio-label"><input type="radio" name="am-edit-option-order" value="shuffle" ${editor.optionOrder === 'shuffle' ? 'checked' : ''}> 打乱</label>
                            </div>
                        </div>
                        <div class="form-group">
                            <label>最小作答时间限制（分钟）</label>
                            <input type="number" class="form-input" id="am-edit-min-answer-min" value="${String(editor.minAnswerMin ?? '')}" min="0" max="300" placeholder="例如：5">
                        </div>
                        <div class="form-group">
                            <label>启用迟到禁入</label>
                            <div class="radio-group" style="flex-direction:column;align-items:flex-start;gap:10px;">
                                <label class="checkbox-label" style="display:flex;align-items:center;gap:8px;">
                                    <input type="checkbox" id="am-edit-late-enabled" ${lateEnabled ? 'checked' : ''}>
                                    开启
                                </label>
                                ${lateEnabled ? `
                                    <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
                                        <span style="color:rgba(17,17,17,.72);font-weight:700;">允许迟到时长</span>
                                        <input type="number" class="form-input" id="am-edit-late-min" value="${lateForbidMin}" min="1" max="120" style="width:140px;">
                                        <span style="color:rgba(17,17,17,.62);">分钟</span>
                                    </div>
                                ` : ''}
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            ${type === 'personality' ? '' : `
                <div class="am-editor-section">
                    <div class="am-editor-section-title">评分设置</div>
                    <div class="form-group">
                        <div class="radio-group" style="flex-direction:column;align-items:flex-start;gap:10px;">
                            <label class="radio-label"><input type="radio" name="am-edit-blank-scoring" value="subjective" ${blankScoringMode === 'subjective' ? 'checked' : ''}> 填空题设为主观题</label>
                            <label class="radio-label"><input type="radio" name="am-edit-blank-scoring" value="objective" ${blankScoringMode === 'objective' ? 'checked' : ''}> 填空题设为客观题由系统评分</label>
                        </div>
                        ${blankScoringMode === 'objective' ? `
                            <div style="margin-top:10px;padding:10px 12px;border:1px solid rgba(0,0,0,.08);border-radius:12px;background:rgba(0,0,0,.02);">
                                <div style="font-weight:800;color:rgba(17,17,17,.78);margin-bottom:8px;">匹配方式</div>
                                <div class="radio-group" style="gap:18px;flex-wrap:wrap;">
                                    <label class="radio-label"><input type="radio" name="am-edit-blank-match-mode" value="exact" ${blankMatchMode === 'exact' ? 'checked' : ''}> 完全匹配</label>
                                    <label class="radio-label"><input type="radio" name="am-edit-blank-match-mode" value="smart" ${blankMatchMode === 'smart' ? 'checked' : ''}> 宽松匹配</label>
                                </div>
                                ${blankMatchMode === 'smart' ? `
                                    <div style="margin-top:10px;display:flex;gap:18px;flex-wrap:wrap;">
                                        <label class="checkbox-label" style="display:flex;align-items:center;gap:8px;">
                                            <input type="checkbox" id="am-edit-blank-smart-ignore-case" ${blankSmartIgnoreCase ? 'checked' : ''}>
                                            填空题答案不区分大小写（勾选后，英文大写和小写都可以得分）
                                        </label>
                                        <label class="checkbox-label" style="display:flex;align-items:center;gap:8px;">
                                            <input type="checkbox" id="am-edit-blank-smart-ignore-symbol" ${blankSmartIgnoreSymbol ? 'checked' : ''}>
                                            填空题答案忽略符号（勾选后，答案内符号与标准答案不同也给分）
                                        </label>
                                    </div>
                                    <div style="margin-top:6px;color:rgba(17,17,17,.52);font-size:12px;line-height:1.7;">选择宽松匹配时需至少勾选一项（可多选）。</div>
                                ` : ''}
                            </div>
                        ` : ''}
                    </div>
                </div>
            `}

            ${isSubjective ? `
                <div class="am-editor-section">
                    <div class="am-editor-section-title">主观题阅卷</div>
                    <div class="form-group">
                        <label>评分方式 <span class="required">*</span></label>
                        <div class="radio-group">
                            <label class="radio-label"><input type="radio" name="am-edit-marking-mode" value="manual" checked> 人工阅卷</label>
                        </div>
                    </div>
                    <div class="form-group">
                        <label>阅卷时间设置 <span class="required">*</span></label>
                        <div class="radio-group" style="flex-direction:row;align-items:center;gap:18px;flex-wrap:wrap;">
                            <label class="radio-label"><input type="radio" name="am-edit-marking-time" value="after_end" ${markingTimeLimit === 'after_end' ? 'checked' : ''}> 测评截止后立即开放阅卷</label>
                            <label class="radio-label"><input type="radio" name="am-edit-marking-time" value="anytime" ${markingTimeLimit === 'anytime' ? 'checked' : ''}> 测评开始后可阅卷</label>
                        </div>
                    </div>
                    <div class="form-group">
                        <label>阅卷教师设置 <span class="required">*</span></label>
                        <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap;">
                            <input class="form-input" type="text" readonly value="已选择 ${graderCount} 人">
                            <button class="btn btn-outline btn-sm" type="button" id="am-edit-grader-open">选择</button>
                        </div>
                        <div style="margin-top:6px;color:rgba(17,17,17,.52);font-size:12px;line-height:1.7;">多人阅卷时，随机分配带待阅卷学生</div>
                    </div>
                </div>
            ` : ''}
        `;
        refreshEditorActions();
    };

    function refreshEditorActions() {
        if (!editor) return;
        const validateAll = validateEditorAll();
        editorPublish.disabled = !validateAll;
        editorPublish.title = validateAll ? '' : '请先完成内容/基础信息/选人/时间与次数等必填项后再发布';
    }

    let detailTab = 'settings';
    const resultsQuestionState = {
        loadedForId: '',
        loading: false,
        error: '',
        q: '',
        type: 'all',
        accMin: '',
        sortKey: 'no',
        sortDir: 'asc',
        expandedIds: new Set(),
        activeQid: '',
        questions: []
    };

    const renderResults = (it) => {
        const box = document.getElementById('am-results-box');
        if (!box || !it) return;
        const people = Array.isArray(it.people) ? it.people : [];
        people.forEach(ensureMetrics);

        const total = people.length;
        const submitted = people.filter(p => p.status === 'submitted');
        const scored = submitted.filter(p => p.score != null && Number.isFinite(Number(p.score)));
        const passLine = Number(it.passPercent);
        const passPct = Number.isFinite(passLine) ? passLine : 60;
        const passCount = scored.filter(p => Number(p.score) >= passPct).length;
        const avgScore = scored.length ? (scored.reduce((s, p) => s + Number(p.score || 0), 0) / scored.length) : null;
        const minScore = scored.length ? Math.min(...scored.map(p => Number(p.score))) : null;
        const maxScore = scored.length ? Math.max(...scored.map(p => Number(p.score))) : null;
        const avgDuration = scored.length ? (scored.reduce((s, p) => s + Number(p.durationMin || 0), 0) / scored.length) : null;

        const completionRate = total ? (submitted.length / total) * 100 : 0;
        const passRate = scored.length ? (passCount / scored.length) * 100 : 0;

        const fmt1 = (n) => (Number.isFinite(n) ? String(Math.round(n * 10) / 10) : '--');
        const fmt0 = (n) => (Number.isFinite(n) ? String(Math.round(n)) : '--');

        const buckets = [
            { key: 'lt60', label: '<60', min: -Infinity, max: 60 },
            { key: '60_69', label: '60–69', min: 60, max: 70 },
            { key: '70_79', label: '70–79', min: 70, max: 80 },
            { key: '80_89', label: '80–89', min: 80, max: 90 },
            { key: '90_100', label: '90–100', min: 90, max: Infinity }
        ];
        const denseBuckets = Array.from({ length: 10 }).map((_, i) => {
            const min = i * 10;
            const max = i === 9 ? Infinity : (i + 1) * 10;
            const label = i === 9 ? '90–100' : `${min}–${max - 1}`;
            return { key: `b${i}`, label, min, max: i === 9 ? 101 : max };
        });
        const baseBuckets = (scored.length >= 20 ? denseBuckets : buckets);

        const computeDist = (bkts, list, totalForPct) => bkts.map(b => {
            const cnt = list.filter(p => {
                const v = Number(p.score);
                return v >= b.min && v < b.max;
            }).length;
            const pct = totalForPct ? (cnt / totalForPct) * 100 : 0;
            return { ...b, cnt, pct };
        });

        const distReal = computeDist(baseBuckets, scored, scored.length);
        const useSample = scored.length > 0 && scored.length < 20;
        const dist = (() => {
            if (!useSample) return distReal;
            const avg = avgScore == null ? 70 : Number(avgScore);
            const sigma = 14;
            const centers = baseBuckets.map(b => (Number.isFinite(b.min) && Number.isFinite(b.max) ? (b.min + b.max) / 2 : 95));
            const weights = centers.map(x => {
                const z = (x - avg) / sigma;
                return Math.exp(-0.5 * z * z);
            });
            const sumW = weights.reduce((s, w) => s + w, 0) || 1;
            const totalN = 80;
            const raw = weights.map(w => (w / sumW) * totalN);
            const floors = raw.map(v => Math.floor(v));
            let left = totalN - floors.reduce((s, n) => s + n, 0);
            const remainders = raw.map((v, i) => ({ i, r: v - floors[i] })).sort((a, b) => b.r - a.r);
            for (let i = 0; i < left; i += 1) floors[remainders[i]?.i ?? 0] += 1;
            const noisy = floors.map((v, i) => {
                const n = (hashNum(`${it.id}|${i}|${scored.length}`) % 7) - 3;
                return Math.max(0, v + n);
            });
            const sumNoisy = noisy.reduce((s, n) => s + n, 0) || 1;
            const scaled = noisy.map(v => Math.round((v / sumNoisy) * totalN));
            const sumScaled = scaled.reduce((s, n) => s + n, 0);
            if (sumScaled !== totalN) {
                const idx = scaled.findIndex(() => true);
                if (idx >= 0) scaled[idx] += (totalN - sumScaled);
            }
            return baseBuckets.map((b, i) => {
                const cnt = scaled[i] || 0;
                const pct = (cnt / totalN) * 100;
                return { ...b, cnt, pct, sample: true, totalN };
            });
        })();

        const lineChart = (() => {
            if (!scored.length) {
                return `<div style="margin-top:10px;color:rgba(17,17,17,.55);font-size:13px;">暂无数据</div>`;
            }
            const w = 720;
            const h = 260;
            const padL = 56;
            const padR = 18;
            const padT = 22;
            const padB = 58;
            const cw = w - padL - padR;
            const ch = h - padT - padB;
            const maxCnt = Math.max(1, ...dist.map(d => Number(d.cnt) || 0));
            const xOf = (i) => padL + (dist.length <= 1 ? cw / 2 : (cw * i) / (dist.length - 1));
            const yOf = (cnt) => padT + (ch * (1 - (Number(cnt) || 0) / maxCnt));
            const pts = dist.map((d, i) => ({ x: xOf(i), y: yOf(d.cnt), ...d }));
            const mkPath = () => {
                if (pts.length === 1) return `M ${pts[0].x} ${pts[0].y}`;
                let d = `M ${pts[0].x.toFixed(1)} ${pts[0].y.toFixed(1)}`;
                for (let i = 1; i < pts.length; i += 1) {
                    const p0 = pts[i - 1];
                    const p1 = pts[i];
                    const cx = (p0.x + p1.x) / 2;
                    d += ` C ${cx.toFixed(1)} ${p0.y.toFixed(1)}, ${cx.toFixed(1)} ${p1.y.toFixed(1)}, ${p1.x.toFixed(1)} ${p1.y.toFixed(1)}`;
                }
                return d;
            };
            const pathD = mkPath();
            const areaD = `${pathD} L ${(pts[pts.length - 1]?.x ?? padL).toFixed(1)} ${(padT + ch).toFixed(1)} L ${(pts[0]?.x ?? padL).toFixed(1)} ${(padT + ch).toFixed(1)} Z`;
            const ticks = 4;
            const yTicks = Array.from({ length: ticks + 1 }).map((_, i) => {
                const v = Math.round((maxCnt * i) / ticks);
                const y = yOf(v);
                return { v, y };
            });
            const esc = (s) => String(s ?? '').replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;').replace(/'/g, '&#39;');
            const grid = yTicks.map(t => `<line x1="${padL}" y1="${t.y}" x2="${w - padR}" y2="${t.y}" stroke="rgba(0,0,0,.06)" stroke-width="1"/>`).join('');
            const yLabels = yTicks.map(t => `<text x="${padL - 10}" y="${t.y + 4}" text-anchor="end" font-size="12" fill="rgba(17,17,17,.55)" font-weight="700">${t.v}</text>`).join('');
            const xLabels = pts.map((p, i) => `<text x="${p.x}" y="${h - 18}" text-anchor="middle" font-size="12" fill="rgba(17,17,17,.55)" font-weight="700">${esc(p.label)}</text>`).join('');
            const dots = pts.map(p => `
                <circle cx="${p.x}" cy="${p.y}" r="5.5" fill="#6c5dd3" stroke="#ffffff" stroke-width="2">
                    <title>${esc(p.label)}：${p.cnt} 人</title>
                </circle>
            `).join('');
            return `
                <div class="am-score-line">
                    <svg viewBox="0 0 ${w} ${h}" role="img" aria-label="分数分布折线图">
                        <defs>
                            <linearGradient id="amLineGrad" x1="0" y1="0" x2="1" y2="0">
                                <stop offset="0%" stop-color="#6c5dd3" stop-opacity="0.95"/>
                                <stop offset="100%" stop-color="#8b5cf6" stop-opacity="0.95"/>
                            </linearGradient>
                            <linearGradient id="amAreaGrad" x1="0" y1="0" x2="0" y2="1">
                                <stop offset="0%" stop-color="#6c5dd3" stop-opacity="0.18"/>
                                <stop offset="100%" stop-color="#6c5dd3" stop-opacity="0"/>
                            </linearGradient>
                            <filter id="amLineShadow" x="-20%" y="-20%" width="140%" height="160%">
                                <feDropShadow dx="0" dy="8" stdDeviation="10" flood-color="#6c5dd3" flood-opacity="0.20"/>
                            </filter>
                        </defs>
                        ${grid}
                        <line x1="${padL}" y1="${padT + ch}" x2="${w - padR}" y2="${padT + ch}" stroke="rgba(0,0,0,.14)" stroke-width="1"/>
                        <line x1="${padL}" y1="${padT}" x2="${padL}" y2="${padT + ch}" stroke="rgba(0,0,0,.14)" stroke-width="1"/>
                        ${yLabels}
                        <path d="${areaD}" fill="url(#amAreaGrad)"></path>
                        <path d="${pathD}" fill="none" stroke="url(#amLineGrad)" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round" filter="url(#amLineShadow)"/>
                        ${dots}
                        ${xLabels}
                        <text x="${padL - 40}" y="${padT - 6}" font-size="12" fill="rgba(17,17,17,.55)" font-weight="800">人数</text>
                        <text x="${w - padR}" y="${h - 6}" text-anchor="end" font-size="12" fill="rgba(17,17,17,.55)" font-weight="800">分数区间</text>
                    </svg>
                </div>
            `;
        })();

        box.innerHTML = `
            <div class="paper-kpi-row" style="margin-bottom:12px;flex-wrap:wrap;">
                <div class="paper-kpi">
                    <div class="paper-kpi-label">参与人数</div>
                    <div class="paper-kpi-value">${total}</div>
                </div>
                <div class="paper-kpi">
                    <div class="paper-kpi-label">已提交</div>
                    <div class="paper-kpi-value">${submitted.length}</div>
                </div>
                <div class="paper-kpi">
                    <div class="paper-kpi-label">完成率</div>
                    <div class="paper-kpi-value">${fmt1(completionRate)}%</div>
                </div>
                <div class="paper-kpi">
                    <div class="paper-kpi-label">及格率（≥${passPct}%）</div>
                    <div class="paper-kpi-value">${fmt1(passRate)}%</div>
                </div>
            </div>

            <div class="paper-kpi-row" style="margin-bottom:12px;flex-wrap:wrap;">
                <div class="paper-kpi">
                    <div class="paper-kpi-label">平均分</div>
                    <div class="paper-kpi-value">${avgScore == null ? '--' : fmt1(avgScore)}</div>
                </div>
                <div class="paper-kpi">
                    <div class="paper-kpi-label">最高分</div>
                    <div class="paper-kpi-value">${maxScore == null ? '--' : fmt0(maxScore)}</div>
                </div>
                <div class="paper-kpi">
                    <div class="paper-kpi-label">最低分</div>
                    <div class="paper-kpi-value">${minScore == null ? '--' : fmt0(minScore)}</div>
                </div>
                <div class="paper-kpi">
                    <div class="paper-kpi-label">平均用时 <span class="am-kpi-tip">考生进入测试界面至退出的总停留时长平均值</span></div>
                    <div class="paper-kpi-value">${avgDuration == null ? '--' : `${fmt1(avgDuration)} 分钟`}</div>
                </div>
            </div>

            <div style="background:var(--bg-gray);border-radius:var(--radius-md);padding:12px;">
                <div style="font-weight:800;color:rgba(17,17,17,.78);margin-bottom:4px;">分数分布</div>
                <div style="color:rgba(17,17,17,.52);font-size:12px;">共 ${useSample ? (dist[0]?.totalN || 0) : scored.length} 人</div>
                ${lineChart}
            </div>

            <div class="am-qdetail-wrap">
                <div class="am-qdetail-head">
                    <div class="t">测评题目详情</div>
                    <div class="r" style="display:flex;gap:10px;align-items:center;flex-wrap:wrap;">
                        <select class="filter-select" id="am-qdetail-filter-type" style="width:160px;">
                            <option value="all">全部题型</option>
                            <option value="single">单选题</option>
                            <option value="multi">多选题</option>
                            <option value="judge">判断题</option>
                            <option value="blank">填空题</option>
                            <option value="essay">问答题</option>
                            <option value="material">材料题</option>
                        </select>
                        <input class="filter-select" id="am-qdetail-filter-acc" type="number" min="0" max="100" step="0.1" placeholder="正确率≥" style="width:120px;">
                        <button class="btn btn-outline btn-sm" type="button" id="am-qdetail-export">导出统计详情</button>
                    </div>
                </div>
                <div class="am-qdetail-shell" id="am-qdetail-shell">
                    <div class="am-qdetail-left" id="am-qdetail-left"></div>
                    <div class="am-qdetail-right">
                        <div class="am-qcard-sticky am-qcard-v2">
                            <div class="am-qcard-v2-title">试卷答题卡</div>
                            <div class="am-qcard-v2-body" id="am-qcard-grid"></div>
                        </div>
                    </div>
                </div>
            </div>
        `;

        const left = box.querySelector('#am-qdetail-left');
        const cardGrid = box.querySelector('#am-qcard-grid');
        if (!left || !cardGrid) return;

        const typeText = (t) => {
            const map = { single: '单选题', multi: '多选题', judge: '判断题', blank: '填空题', essay: '问答题', material: '材料题' };
            return map[String(t || '')] || '题目';
        };
        const truncate = (s, n) => {
            const v = String(s || '').replace(/\s+/g, ' ').trim();
            return v.length > n ? `${v.slice(0, n)}...` : v;
        };

        const normalizeAnswerDisplay = (q) => {
            try {
                return window.ScoringEngine?.getQuestionAnswerDisplay?.(q) || (q?.answer == null ? '' : String(q.answer));
            } catch {
                return q?.answer == null ? '' : String(q.answer);
            }
        };

        const fetchQuestionBundle = async () => {
            resultsQuestionState.loading = true;
            resultsQuestionState.error = '';
            const loadingHtml = `
                <div class="am-skel-block">
                    <div class="am-skel-line w40"></div>
                    <div class="am-skel-line w90"></div>
                    <div class="am-skel-line w80"></div>
                </div>
                <div class="am-skel-block">
                    <div class="am-skel-line w30"></div>
                    <div class="am-skel-line w95"></div>
                    <div class="am-skel-line w70"></div>
                </div>
                <div class="am-skel-block">
                    <div class="am-skel-line w35"></div>
                    <div class="am-skel-line w92"></div>
                    <div class="am-skel-line w76"></div>
                </div>
            `;
            left.innerHTML = loadingHtml;
            cardGrid.innerHTML = '';

            try {
                // 需求文档 5.1.1.26：题目详情/正确率统计必须来自后端，不使用随机演示数据。
                const aid = String(it?.id || '').trim();
                const [stats, mp] = await Promise.all([
                    apiRequest(`/api/assessments/${encodeURIComponent(aid)}/question-stats`),
                    apiRequest(`/api/assessments/${encodeURIComponent(aid)}/paper`)
                ]);
                const mpQuestions = Array.isArray(mp?.questions) ? mp.questions : [];
                const mpMap = new Map(mpQuestions.map(q => [String(q?.id || ''), q]));
                const bundle = (Array.isArray(stats) ? stats : []).map(s => {
                    const qid = String(s?.questionId || '').trim();
                    const q0 = mpMap.get(qid) || {};
                    return {
                        id: qid,
                        no: Number(s?.no || 0) || 0,
                        type: String(s?.type || q0?.type || ''),
                        score: Number(s?.score ?? q0?.score ?? 0) || 0,
                        stem: String(s?.stem || q0?.stem || q0?.title || ''),
                        materialText: String(q0?.materialText || ''),
                        options: Array.isArray(q0?.options) ? q0.options : [],
                        answer: normalizeAnswerDisplay(q0) || (s?.answer == null ? '' : String(s.answer)),
                        explain: String(q0?.explain || ''),
                        rubric: String(q0?.rubric || ''),
                        dist: s?.dist || {},
                        _acc: Number(s?.correctRate ?? 0) || 0,
                        _correct: Number(s?.correctCount ?? 0) || 0,
                        _total: Number(s?.answerCount ?? 0) || 0,
                        _avgScore: Number(s?.avgScore ?? 0) || 0
                    };
                });
                resultsQuestionState.questions = bundle.sort((a, b) => (Number(a.no || 0) - Number(b.no || 0)));
                resultsQuestionState.loadedForId = String(it.id || '');
                resultsQuestionState.loading = false;
                resultsQuestionState.error = '';
            } catch (err) {
                resultsQuestionState.loading = false;
                resultsQuestionState.error = '加载失败';
            }
        };

        const renderQuestionUI = () => {
            const qs = Array.isArray(resultsQuestionState.questions) ? resultsQuestionState.questions : [];
            const qkw = String(resultsQuestionState.q || '').trim();
            const typeFilter = String(resultsQuestionState.type || 'all');
            const accMin = Number(String(resultsQuestionState.accMin ?? '').trim());
            let list = qs.slice();
            if (qkw) {
                list = list.filter(q => {
                    const hay = `${typeText(q.type)} ${q.stem || ''} ${q.materialText || ''}`;
                    return String(hay).includes(qkw);
                });
            }
            if (typeFilter !== 'all') {
                list = list.filter(q => String(q?.type || '') === typeFilter);
            }
            if (Number.isFinite(accMin)) {
                list = list.filter(q => Number(q?._acc || 0) >= accMin);
            }
            const dir = resultsQuestionState.sortDir === 'desc' ? -1 : 1;
            const key = resultsQuestionState.sortKey;
            list.sort((a, b) => {
                if (key === 'type') return String(typeText(a.type)).localeCompare(String(typeText(b.type)), 'zh-CN') * dir;
                if (key === 'acc') return (Number(a._acc || 0) - Number(b._acc || 0)) * dir;
                return (Number(a.no || 0) - Number(b.no || 0)) * dir;
            });

            const fmtAcc = (v) => `${Math.round(Number(v || 0) * 10) / 10}%`;
            const buildDetail = (q) => {
                const optText = Array.isArray(q.options) && q.options.length ? q.options.map(o => `${String(o.k || o.label || '')}. ${String(o.t || o.text || '')}`).join('\n') : '';
                const extra = String(q.type || '') === 'essay' ? `<div class="am-qkv"><div class="k">评判标准</div><div class="v">${String(q.rubric || '--')}</div></div>` : '';
                const material = String(q.type || '') === 'material' ? `<div class="am-qkv"><div class="k">材料内容</div><div class="v">${String(q.materialText || '--')}</div></div>` : '';
                return `
                    <div class="am-qdetail-body">
                        ${material}
                        <div class="am-qkv"><div class="k">分值</div><div class="v">${Number(q.score || 0)} 分</div></div>
                        <div class="am-qkv"><div class="k">答案</div><div class="v">${String(q.answer || '--')}</div></div>
                        ${optText ? `<div class="am-qkv"><div class="k">选项</div><div class="v">${optText}</div></div>` : ''}
                        <div class="am-qkv"><div class="k">解析</div><div class="v">${String(q.explain || '--')}</div></div>
                        ${extra}
                    </div>
                `;
            };

            left.innerHTML = list.map(q => {
                const qid = String(q.id || '');
                const expanded = resultsQuestionState.expandedIds.has(qid);
                const active = qid && qid === String(resultsQuestionState.activeQid || '');
                return `
                    <div class="am-qitem ${active ? 'active' : ''}" data-am-qitem="${qid}">
                        <div style="display:flex;align-items:stretch;gap:10px;">
                            <button class="am-qitem-head" type="button" data-am-q-action="toggle" data-am-qid="${qid}" style="flex:1;min-width:0;">
                                <div class="l">
                                    <span class="no">${q.no}</span>
                                    <span class="type">${typeText(q.type)}</span>
                                    <span class="sum">${truncate(q.stem || q.materialText || '', 26) || '--'}</span>
                                </div>
                                <div class="r">
                                    <span class="chev">${expanded ? '收起' : '展开'}</span>
                                </div>
                            </button>
                            <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap;justify-content:flex-end;padding:8px 10px;">
                                <span class="acc">正确率${fmtAcc(q._acc)}</span>
                                <span style="color:rgba(17,17,17,.62);font-weight:700;">正确人数/总人数${q._correct}/${q._total}</span>
                                <button class="btn btn-outline btn-sm" type="button" data-am-q-action="answers" data-am-qid="${qid}">作答情况</button>
                            </div>
                        </div>
                        ${expanded ? buildDetail(q) : ''}
                    </div>
                `;
            }).join('') || `<div class="am-qempty">暂无匹配题目。</div>`;

            const ordered = list.slice().sort((a, b) => (Number(a.no || 0) - Number(b.no || 0)));
            const mkBtn = (q, variant) => {
                const qid = String(q.id || '');
                const active = qid && qid === String(resultsQuestionState.activeQid || '');
                return `<button class="am-qcard-btn2 ${variant} ${active ? 'active' : ''}" type="button" data-am-q-action="jump" data-am-qid="${qid}">${q.no}</button>`;
            };
            const mkTypeRow = (typeKey, label, variant) => {
                const items = ordered.filter(q => String(q.type || '') === typeKey);
                if (!items.length) return '';
                return `
                    <div class="am-qcard-type2">
                        <div class="k">${label}</div>
                        <div class="v">${items.map(q => mkBtn(q, variant)).join('')}</div>
                    </div>
                `;
            };
            const objRows = [
                mkTypeRow('single', '单选题', 'obj'),
                mkTypeRow('multi', '多选题', 'obj'),
                mkTypeRow('judge', '判断题', 'obj'),
                mkTypeRow('blank', '填空题', 'obj')
            ].join('');
            const subRows = [
                mkTypeRow('essay', '问答题', 'sub'),
                mkTypeRow('material', '材料题', 'sub')
            ].join('');
            cardGrid.innerHTML = `
                ${objRows || `<div class="am-qcard-empty">暂无题目</div>`}
                ${subRows || ``}
            `;
        };

        const openAnswersModal = (qid) => {
            const modalId = 'am-qanswers-modal';
            let modal = document.getElementById(modalId);
            if (!modal) {
                modal = document.createElement('div');
                modal.className = 'modal-overlay';
                modal.id = modalId;
                modal.innerHTML = `
                    <div class="modal-container large-modal">
                        <div class="modal-header">
                            <h3 id="am-qanswers-title">作答情况</h3>
                            <button class="btn-icon" type="button" data-am-qanswers-close><i class="ri-close-line"></i></button>
                        </div>
                        <div class="modal-body">
                            <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap;justify-content:space-between;margin-bottom:12px;">
                                <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap;">
                                    <input class="form-input" id="am-qanswers-search" placeholder="搜索学生姓名..." style="width:min(320px, 60vw);">
                                    <button class="btn btn-outline btn-sm" type="button" id="am-qanswers-search-btn">搜索</button>
                                </div>
                                <button class="btn btn-outline btn-sm" type="button" id="am-qanswers-export">一键导出</button>
                            </div>
                            <div class="table-container" style="border-radius:12px;box-shadow:none;border:1px solid rgba(0,0,0,.08);">
                                <table class="data-table">
                                    <thead>
                                        <tr>
                                            <th style="width:140px;">学生姓名</th>
                                            <th class="am-sortable" data-am-qanswers-sort="score" style="width:90px;">得分<span class="am-sort-ind none" data-am-qanswers-ind="score"></span></th>
                                            <th style="width:90px;">题目分值</th>
                                            <th style="width:160px;">正确答案</th>
                                            <th>作答内容</th>
                                        </tr>
                                    </thead>
                                    <tbody id="am-qanswers-body"></tbody>
                                </table>
                            </div>
                            <div id="am-qanswers-stats" style="margin-top:10px;color:rgba(17,17,17,.62);line-height:1.8;"></div>
                            <div style="display:flex;gap:10px;align-items:center;justify-content:flex-end;margin-top:12px;flex-wrap:wrap;">
                                <button class="btn btn-outline btn-sm" type="button" id="am-qanswers-prev">上一页</button>
                                <div id="am-qanswers-page" style="color:rgba(17,17,17,.62);font-weight:800;">1/1</div>
                                <button class="btn btn-outline btn-sm" type="button" id="am-qanswers-next">下一页</button>
                            </div>
                            <div id="am-qanswers-msg" style="margin-top:10px;color:rgba(17,17,17,.56);font-size:12px;"></div>
                        </div>
                        <div class="modal-footer">
                            <button class="btn btn-primary" type="button" data-am-qanswers-close>关闭</button>
                        </div>
                    </div>
                `;
                document.body.appendChild(modal);
                Array.from(modal.querySelectorAll('[data-am-qanswers-close]')).forEach(btn => btn.addEventListener('click', () => modal.classList.add('hidden')));
            }
            modal.classList.remove('hidden');

            const titleEl = modal.querySelector('#am-qanswers-title');
            const bodyEl = modal.querySelector('#am-qanswers-body');
            const msgEl = modal.querySelector('#am-qanswers-msg');
            const statsEl = modal.querySelector('#am-qanswers-stats');
            const searchEl = modal.querySelector('#am-qanswers-search');
            const searchBtn = modal.querySelector('#am-qanswers-search-btn');
            const prevBtn = modal.querySelector('#am-qanswers-prev');
            const nextBtn = modal.querySelector('#am-qanswers-next');
            const pageEl = modal.querySelector('#am-qanswers-page');
            const scoreInd = modal.querySelector('[data-am-qanswers-ind="score"]');
            const exportBtn = modal.querySelector('#am-qanswers-export');

            let keyword = '';
            let sortDir = 'desc';
            let lastRowsAll = [];
            let lastQ0 = null;

            const qx = (resultsQuestionState.questions || []).find(x => String(x.id || '') === String(qid || '')) || null;
            if (titleEl) titleEl.textContent = `作答情况 · 第 ${qx?.no || '--'} 题`;

            const fetch = async () => {
                if (!bodyEl || !pageEl) return;
                const theadRow = modal.querySelector('thead tr');
                if (theadRow) {
                    theadRow.innerHTML = `
                        <th style="width:180px;">选项/答案</th>
                        <th style="width:90px;">人数</th>
                        <th style="width:90px;">占比</th>
                        <th>备注</th>
                    `;
                }
                bodyEl.innerHTML = `<tr><td colspan="4" style="padding:14px;color:rgba(17,17,17,.55);">加载中...</td></tr>`;
                if (msgEl) msgEl.textContent = '';
                if (statsEl) statsEl.textContent = '';

                const q0 = resultsQuestionState.questions.find(x => String(x.id) === String(qid)) || null;
                lastQ0 = q0;
                const total = Number(q0?._total || 0) || 0;
                const dist = q0?.dist && typeof q0.dist === 'object' ? q0.dist : {};

                const rows = [];
                if (dist.optionCounts && typeof dist.optionCounts === 'object') {
                    Object.entries(dist.optionCounts).forEach(([k, v]) => rows.push({ key: String(k || ''), cnt: Number(v || 0) || 0, note: '选项命中' }));
                }
                if (dist.comboCounts && typeof dist.comboCounts === 'object') {
                    Object.entries(dist.comboCounts).forEach(([k, v]) => rows.push({ key: String(k || ''), cnt: Number(v || 0) || 0, note: '多选组合' }));
                }
                if (Array.isArray(dist.topAnswers)) {
                    dist.topAnswers.forEach(x => {
                        const key = String(x?.value || '').trim();
                        if (!key) return;
                        rows.push({ key, cnt: Number(x?.count || 0) || 0, note: '填空Top答案' });
                    });
                }

                const filtered = keyword ? rows.filter(r => String(r.key || '').includes(keyword)) : rows;
                filtered.sort((a, b) => (Number(b.cnt || 0) - Number(a.cnt || 0)) * (sortDir === 'asc' ? -1 : 1));
                lastRowsAll = filtered.slice();

                const fmtPct = (cnt) => total > 0 ? `${Math.round((cnt * 10000) / total) / 100}%` : '--';
                bodyEl.innerHTML = filtered.map(r => `
                    <tr>
                        <td style="white-space:pre-wrap;word-break:break-word;">${String(r.key || '--')}</td>
                        <td>${String(r.cnt ?? 0)}</td>
                        <td>${fmtPct(Number(r.cnt || 0))}</td>
                        <td style="white-space:pre-wrap;word-break:break-word;">${String(r.note || '')}</td>
                    </tr>
                `).join('') || `<tr><td colspan="4" style="padding:14px;color:rgba(17,17,17,.55);">暂无数据。</td></tr>`;
                pageEl.textContent = `1/1`;
                if (prevBtn) prevBtn.disabled = true;
                if (nextBtn) nextBtn.disabled = true;
                if (msgEl) msgEl.textContent = `共 ${filtered.length} 条分布记录`;
                if (statsEl) statsEl.textContent = `作答人数：${String(total)}；正确人数：${String(q0?._correct ?? 0)}；正确率：${Math.round(Number(q0?._acc || 0) * 10) / 10}%；平均分：${String(q0?._avgScore ?? '--')}。`;
            };

            if (searchBtn) searchBtn.onclick = () => {
                keyword = String(searchEl?.value || '').trim();
                fetch();
            };
            if (searchEl) searchEl.onkeydown = (e) => {
                if (e.key === 'Enter') {
                    keyword = String(searchEl?.value || '').trim();
                    fetch();
                }
            };
            if (prevBtn) prevBtn.onclick = () => { };
            if (nextBtn) nextBtn.onclick = () => { };
            if (exportBtn) exportBtn.onclick = () => {
                if (!lastRowsAll.length) {
                    toast('暂无可导出的作答记录', 'warning');
                    return;
                }
                const qNo = lastQ0?.no || qx?.no || '';
                const filename = `${String(it?.name || '测评')}-第${qNo || ''}题-作答分布.xls`.replace(/[\\/:*?"<>|]/g, '_');
                const rows = lastRowsAll.map(r => ([String(r.key || ''), String(r.cnt ?? ''), '', String(r.note || '')]));
                downloadExcel(filename, ['选项/答案', '人数', '占比(%)', '备注'], rows);
            };
            if (scoreInd) scoreInd.classList.add('none');

            fetch();
        };

        const exportQuestionStats = () => {
            const aid = String(it?.id || '').trim();
            if (!aid) return;
            const filename = `${String(it?.name || '测评')}-统计详情.xlsx`.replace(/[\\/:*?"<>|]/g, '_');
            downloadBackendFile(`/api/assessments/${encodeURIComponent(aid)}/question-stats/export`, filename)
                .catch(() => {
                    const qs = Array.isArray(resultsQuestionState.questions) ? resultsQuestionState.questions : [];
                    if (!qs.length) {
                        toast('暂无可导出的统计数据', 'warning');
                        return;
                    }
                    const rows = qs.slice().sort((a, b) => (Number(a.no || 0) - Number(b.no || 0))).map(q => ([
                        String(q?.no || ''),
                        String(q?.type || ''),
                        String(q?.score ?? ''),
                        String(q?.answer ?? ''),
                        `${Math.round(Number(q?._acc || 0) * 10) / 10}%`,
                        String(q?._correct ?? ''),
                        String(q?._total ?? ''),
                        String(q?.stem || '').replace(/\s+/g, ' ').trim()
                    ]));
                    downloadExcel(`${String(it?.name || '测评')}-统计详情.xls`, ['题号', '题型', '题目分值', '正确答案', '正确率', '正确人数', '总人数', '题干'], rows);
                });
        };

        const bindQuestionEvents = () => {
            const exportBtn = box.querySelector('#am-qdetail-export');
            if (exportBtn && exportBtn.getAttribute('data-bound') !== '1') {
                exportBtn.setAttribute('data-bound', '1');
                exportBtn.addEventListener('click', exportQuestionStats);
            }
            const typeSel = box.querySelector('#am-qdetail-filter-type');
            if (typeSel && typeSel.getAttribute('data-bound') !== '1') {
                typeSel.setAttribute('data-bound', '1');
                typeSel.value = String(resultsQuestionState.type || 'all');
                typeSel.addEventListener('change', () => {
                    resultsQuestionState.type = String(typeSel.value || 'all');
                    renderQuestionUI();
                });
            }
            const accInput = box.querySelector('#am-qdetail-filter-acc');
            if (accInput && accInput.getAttribute('data-bound') !== '1') {
                accInput.setAttribute('data-bound', '1');
                accInput.value = String(resultsQuestionState.accMin ?? '');
                const apply = () => {
                    resultsQuestionState.accMin = String(accInput.value ?? '').trim();
                    renderQuestionUI();
                };
                accInput.addEventListener('change', apply);
                accInput.addEventListener('keydown', (e) => {
                    if (e.key !== 'Enter') return;
                    apply();
                    accInput.blur();
                });
            }
            left.addEventListener('click', (e) => {
                const toggle = e.target.closest?.('[data-am-q-action="toggle"]');
                if (toggle) {
                    const qid = String(toggle.getAttribute('data-am-qid') || '');
                    if (!qid) return;
                    if (resultsQuestionState.expandedIds.has(qid)) resultsQuestionState.expandedIds.delete(qid);
                    else resultsQuestionState.expandedIds.add(qid);
                    resultsQuestionState.activeQid = qid;
                    renderQuestionUI();
                    return;
                }
                const answersBtn = e.target.closest?.('[data-am-q-action="answers"]');
                if (answersBtn) {
                    const qid = String(answersBtn.getAttribute('data-am-qid') || '');
                    if (!qid) return;
                    openAnswersModal(qid);
                }
            });
            cardGrid.addEventListener('click', (e) => {
                const btn = e.target.closest?.('[data-am-q-action="jump"]');
                if (!btn) return;
                const qid = String(btn.getAttribute('data-am-qid') || '');
                if (!qid) return;
                resultsQuestionState.activeQid = qid;
                resultsQuestionState.expandedIds.add(qid);
                renderQuestionUI();
                const el = left.querySelector(`[data-am-qitem="${qid}"]`);
                el?.scrollIntoView?.({ block: 'nearest', behavior: 'smooth' });
            });
        };

        const init = async () => {
            if (resultsQuestionState.loadedForId !== String(it.id || '')) {
                resultsQuestionState.expandedIds = new Set();
                resultsQuestionState.activeQid = '';
                resultsQuestionState.q = '';
                resultsQuestionState.type = 'all';
                resultsQuestionState.accMin = '';
                resultsQuestionState.sortKey = 'no';
                resultsQuestionState.sortDir = 'asc';
                resultsQuestionState.questions = [];
                resultsQuestionState.loadedForId = '';
            }
            bindQuestionEvents();
            if (!resultsQuestionState.questions.length && !resultsQuestionState.loading) {
                await fetchQuestionBundle();
            }
            if (resultsQuestionState.error) {
                left.innerHTML = `
                    <div class="am-qerror">
                        <div class="t">题目详情加载失败</div>
                        <button class="btn btn-primary btn-sm" type="button" id="am-qdetail-retry">重试</button>
                    </div>
                `;
                cardGrid.innerHTML = '';
                box.querySelector('#am-qdetail-retry')?.addEventListener('click', async () => {
                    await fetchQuestionBundle();
                    renderQuestionUI();
                });
                return;
            }
            if (!resultsQuestionState.activeQid && resultsQuestionState.questions.length) resultsQuestionState.activeQid = String(resultsQuestionState.questions[0].id || '');
            renderQuestionUI();
        };

        init();
    };

    const setTab = (key) => {
        detailTab = key || 'settings';
        const current = detailTab;
        const btns = Array.from(detailPanel.querySelectorAll('[data-am-tab]'));
        btns.forEach(b => b.classList.toggle('active', b.getAttribute('data-am-tab') === current));
        const map = {
            settings: document.getElementById('am-panel-settings'),
            participants: document.getElementById('am-panel-participants'),
            results: document.getElementById('am-panel-results')
        };
        Object.entries(map).forEach(([k, el]) => {
            if (!el) return;
            el.classList.toggle('hidden', k !== current);
        });
        const it = getItemById(activeId);
        if (!it) return;
        if (current === 'settings') renderSettings(it);
        if (current === 'participants') renderParticipants(it);
        if (current === 'results') renderResults(it);
    };

    const updateStatusAfterEnd = (it) => {
        if (!it) return;
        it.runStatus = (it.needMarking === true && it.markingCompleted !== true) ? 'marking' : 'ended';
        normalizeAssessmentItem(it);
    };

    const publishScores = async (it) => {
        if (!it || !canPublishScore(it)) return;
        try {
            await apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}/score-status?value=published`, { method: 'POST' });
        } catch (e) {
            // 兼容后端未更新/未重启导致的 404：提示用户修复方式，避免“无响应/不知所措”。
            if (String(e?.message || '').includes('HTTP 404')) {
                toast('发布失败：后端接口不存在（请重启后端到最新代码）', 'error');
            } else {
                toast(`发布失败：${e?.message || e}`, 'error');
            }
            return;
        }
        it.scoreStatus = 'published';
        normalizeAssessmentItem(it);
        if (it.content?.testType && it.content?.testId) {
            setStudentRelease(it.content.testType, it.content.testId, { scorePublished: true });
        }
        persist();
        renderList();
        renderDetail(it);
    };

    const withdrawScores = async (it) => {
        if (!it) return;
        if (String(it.scoreStatus || 'unpublished') !== 'published') return;
        try {
            await apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}/score-status?value=unpublished`, { method: 'POST' });
        } catch (e) {
            if (String(e?.message || '').includes('HTTP 404')) {
                toast('撤回失败：后端接口不存在（请重启后端到最新代码）', 'error');
            } else {
                toast(`撤回失败：${e?.message || e}`, 'error');
            }
            return;
        }
        it.scoreStatus = 'unpublished';
        normalizeAssessmentItem(it);
        if (it.content?.testType && it.content?.testId) {
            setStudentRelease(it.content.testType, it.content.testId, { scorePublished: false });
        }
        persist();
        renderList();
        renderDetail(it);
    };

    let pendingScoreAction = null;
    const openScoreConfirm = ({ title, body, onOk }) => {
        if (!scoreConfirmModal) return;
        pendingScoreAction = typeof onOk === 'function' ? onOk : null;
        if (scoreConfirmTitle) scoreConfirmTitle.textContent = String(title || '确认操作');
        if (scoreConfirmBody) scoreConfirmBody.textContent = String(body || '');
        scoreConfirmModal.classList.remove('hidden');
    };
    const closeScoreConfirm = () => {
        if (!scoreConfirmModal) return;
        scoreConfirmModal.classList.add('hidden');
        pendingScoreAction = null;
    };

    const openAddPeople = (it) => {
        if (!addPeopleModal || !addPeopleBody) return;
        addPeopleSelection = new Set();
        const existing = new Set((it.people || []).map(p => p.id));
        const candidates = demoPeople.filter(p => !existing.has(p.id));
        addPeopleBody.innerHTML = candidates.length ? `
            <div style="display:grid;gap:8px;">
                ${candidates.map(p => `
                    <label class="checkbox-label" style="display:flex;align-items:center;gap:8px;">
                        <input type="checkbox" data-am-add-person="${p.id}">
                        <span>${p.className} · ${p.name}</span>
                    </label>
                `).join('')}
            </div>
        ` : `<div style="color:rgba(17,17,17,.58);line-height:1.8;">暂无可补人员。</div>`;
        addPeopleModal.classList.remove('hidden');
    };

    const closeAddPeople = () => {
        addPeopleModal?.classList.add('hidden');
        addPeopleSelection = new Set();
    };

    view.addEventListener('click', (e) => {
        const tabBtn = e.target.closest?.('[data-am-tab]');
        if (tabBtn && detailPanel && !detailPanel.classList.contains('hidden')) {
            setTab(tabBtn.getAttribute('data-am-tab') || 'participants');
            return;
        }
        const row = e.target.closest?.('tr[data-am-id]');
        const actionBtn = e.target.closest?.('[data-am-action]');
        if (row && actionBtn) {
            const id = row.getAttribute('data-am-id');
            const action = actionBtn.getAttribute('data-am-action');
            const it = getItemById(id);
            if (!it) return;
            normalizeAssessmentItem(it);
            if (action === 'detail') {
                showDetail(id);
            }
            if (action === 'clone') {
                cloneAssessment(it).then((newId) => { if (newId) showDetail(newId); });
                return;
            }
            if (action === 'copy_link') {
                const rs = String(it.runStatus || it.status || '');
                if (rs === 'draft' || rs === 'ended') return;
                const url = buildAssessmentRunUrl(it);
                openLinkModal(url);
                copyText(url).then((ok) => { if (ok) showToast('已复制'); });
            }
            if (action === 'qr') {
                const rs = String(it.runStatus || it.status || '');
                if (rs === 'draft' || rs === 'ended') return;
                openQrModal(buildAssessmentRunUrl(it));
            }
            if (action === 'publish_scores') {
                openScoreConfirm({
                    title: '确认发布成绩',
                    body: `发布后，学生端可查看本次测评成绩。是否确认发布？`,
                    onOk: () => publishScores(it)
                });
                return;
            }
            if (action === 'withdraw_scores') {
                openScoreConfirm({
                    title: '确认撤回成绩',
                    body: `撤回后，学生端将不可查看本次测评成绩。是否确认撤回？`,
                    onOk: () => withdrawScores(it)
                });
                return;
            }
            if (action === 'delete') {
                const rs = String(it.runStatus || it.status || '');
                if (rs !== 'draft') return;
                // 删除草稿测评：优先删除后端数据，确保刷新后仍不存在
                apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}`, { method: 'DELETE' })
                    .then(() => refreshAssessmentsFromBackend({ keepActive: false }))
                    .catch((e2) => {
                        items = items.filter(x => x.id !== it.id);
                        persist();
                        renderList();
                        showToast(`已从本地移除，但后端删除失败：${e2?.message || e2}`, 'warning');
                    });
            }
            return;
        }
    });

    view.addEventListener('change', (e) => {
        const t = e.target;
        if (!t) return;
        if (t.id === 'am-filter-status' || t.id === 'am-filter-score' || t.id === 'am-filter-type' || t.id === 'am-filter-required') {
            renderList();
        }
    });

    createBtn.addEventListener('click', async () => {
        await loadPaperOptions();
        resetEditor('');
        showEditor();
        renderEditor();
    });

    scoreConfirmClose?.addEventListener('click', closeScoreConfirm);
    scoreConfirmCancel?.addEventListener('click', closeScoreConfirm);
    scoreConfirmModal?.addEventListener('click', (e) => { if (e.target === scoreConfirmModal) closeScoreConfirm(); });
    scoreConfirmOk?.addEventListener('click', () => {
        const fn = pendingScoreAction;
        closeScoreConfirm();
        try { fn?.(); } catch { }
    });

    // 详情页：复制/发布/开始/结束
    detailCloneBtn?.addEventListener('click', async () => {
        const it = getItemById(activeId);
        if (!it) return;
        const newId = await cloneAssessment(it);
        if (newId) showDetail(newId);
    });

    detailPublishBtn?.addEventListener('click', async () => {
        const it = getItemById(activeId);
        if (!it) return;
        const ok = await (window.UiDialog?.confirm?.('确认发布该测评？发布后会生成测评链接，可供学生作答。') ?? Promise.resolve(confirm('确认发布该测评？发布后会生成测评链接，可供学生作答。')));
        if (!ok) return;
        try {
            try {
                const ids = (Array.isArray(it.people) ? it.people : []).map(p => String(p?.id || '').trim()).filter(Boolean).sort();
                if (ids.length) {
                    const rules = (Array.isArray(it._publishScopeRules) && it._publishScopeRules.length)
                        ? it._publishScopeRules
                        : buildPublishScopeRulesFromPeople(it.people);
                    await apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}/publish-scope`, {
                        method: 'POST',
                        body: JSON.stringify({ rules })
                    });
                    it._publishScopeRulesKeyLastSynced = scopeRulesKey(rules);
                }
            } catch (e) {
                showToast(`发布范围同步失败：${e?.message || e}`, 'warning');
            }
            await apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}/status?value=not_started`, { method: 'POST' });
            await refreshAssessmentsFromBackend({ keepActive: true });
            const latest = getItemById(activeId);
            if (latest) openPublishSuccess(buildAssessmentRunUrl(latest));
        } catch (e) {
            showToast(`发布失败：${e?.message || e}`, 'error');
        }
    });

    detailStartBtn?.addEventListener('click', async () => {
        const it = getItemById(activeId);
        if (!it) return;
        const ok = await (window.UiDialog?.confirm?.('确认开始测评？开始后学生端可立即作答。') ?? Promise.resolve(confirm('确认开始测评？开始后学生端可立即作答。')));
        if (!ok) return;
        try {
            await apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}/start`, { method: 'POST' });
            await refreshAssessmentsFromBackend({ keepActive: true });
        } catch (e) {
            const msg = String(e?.message || '');
            if (msg.includes('未设置发布范围')) {
                try {
                    const ids = (Array.isArray(it.people) ? it.people : []).map(p => String(p?.id || '').trim()).filter(Boolean).sort();
                    if (ids.length) {
                        const rules = (Array.isArray(it._publishScopeRules) && it._publishScopeRules.length)
                            ? it._publishScopeRules
                            : buildPublishScopeRulesFromPeople(it.people);
                        await apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}/publish-scope`, {
                            method: 'POST',
                            body: JSON.stringify({ rules })
                        });
                        it._publishScopeRulesKeyLastSynced = scopeRulesKey(rules);
                    }
                    await apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}/start`, { method: 'POST' });
                    await refreshAssessmentsFromBackend({ keepActive: true });
                    return;
                } catch (e2) {
                    showToast(`开始失败：${e2?.message || e2}`, 'error');
                    return;
                }
            }
            showToast(`开始失败：${e?.message || e}`, 'error');
        }
    });

    detailEndBtn?.addEventListener('click', async () => {
        const it = getItemById(activeId);
        if (!it) return;
        const ok = await (window.UiDialog?.confirm?.('确认结束测评？结束后不可再提交作答。') ?? Promise.resolve(confirm('确认结束测评？结束后不可再提交作答。')));
        if (!ok) return;
        try {
            await apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}/status?value=ended`, { method: 'POST' });
            await refreshAssessmentsFromBackend({ keepActive: true });
        } catch (e) {
            showToast(`结束失败：${e?.message || e}`, 'error');
        }
    });

    detailPublishScoreBtn?.addEventListener('click', () => {
        const it = getItemById(activeId);
        if (!it) return;
        normalizeAssessmentItem(it);
        if (!canPublishScore(it)) return;
        openScoreConfirm({
            title: '确认发布成绩',
            body: `发布后，学生端可查看本次测评成绩。是否确认发布？`,
            onOk: () => publishScores(it)
        });
    });

    detailWithdrawScoreBtn?.addEventListener('click', () => {
        const it = getItemById(activeId);
        if (!it) return;
        normalizeAssessmentItem(it);
        if (String(it.scoreStatus || 'unpublished') !== 'published') return;
        openScoreConfirm({
            title: '确认撤回成绩',
            body: `撤回后，学生端将不可查看本次测评成绩。是否确认撤回？`,
            onOk: () => withdrawScores(it)
        });
    });

    publishSuccessClose?.addEventListener('click', () => closePublishSuccess());
    publishSuccessOk?.addEventListener('click', () => closePublishSuccess());
    publishSuccessModal?.addEventListener('click', (e) => { if (e.target === publishSuccessModal) closePublishSuccess(); });
    publishSuccessCopy?.addEventListener('click', async () => {
        const url = publishSuccessLink?.value || '';
        if (!url) return;
        if (navigator.clipboard && navigator.clipboard.writeText) {
            try {
                await navigator.clipboard.writeText(url);
                showToast('已复制链接');
                return;
            } catch {
            }
        }
        try {
            publishSuccessLink?.focus?.();
            publishSuccessLink?.select?.();
            document.execCommand('copy');
            showToast('已复制链接');
        } catch {
        }
    });
    publishSuccessQr?.addEventListener('click', () => {
        const url = publishSuccessLink?.value || '';
        if (!url) return;
        downloadQrPlaceholder(url, '测评链接二维码');
    });

    const copyText = async (text) => {
        const v = String(text || '');
        if (!v) return false;
        if (navigator.clipboard && navigator.clipboard.writeText) {
            try {
                await navigator.clipboard.writeText(v);
                return true;
            } catch {
            }
        }
        try {
            const input = document.createElement('input');
            input.value = v;
            document.body.appendChild(input);
            input.select();
            document.execCommand('copy');
            input.remove();
            return true;
        } catch {
            return false;
        }
    };

    linkClose.addEventListener('click', () => closeLinkModal());
    linkCancel.addEventListener('click', () => closeLinkModal());
    linkModal.addEventListener('click', (e) => { if (e.target === linkModal) closeLinkModal(); });
    linkCopy.addEventListener('click', async () => {
        const ok = await copyText(linkInput.value || '');
        if (ok) showToast('已复制');
    });

    qrClose.addEventListener('click', () => closeQrModal());
    qrCancel.addEventListener('click', () => closeQrModal());
    qrModal.addEventListener('click', (e) => { if (e.target === qrModal) closeQrModal(); });
    qrDownload.addEventListener('click', () => {
        const svg = qrBox.querySelector('svg');
        if (!svg) return;
        downloadQrPlaceholder(currentShareUrl, '测评二维码');
    });

    searchBtn?.addEventListener('click', () => renderList());
    searchInput.addEventListener('keydown', (e) => { if (e.key === 'Enter') renderList(); });
    resetBtn.addEventListener('click', () => {
        statusFilter.value = 'all';
        scoreFilter.value = 'all';
        typeFilter.value = 'all';
        requiredFilter.value = 'all';
        searchInput.value = '';
        renderList();
    });

    const validateEditorStep = (step) => {
        if (!editor) return false;
        if (step >= 2 && !String(editor.type || '').trim()) return false;
        const type = editor.type;
        const maxA = Number(editor.maxAttempts || 1) || 1;
        if (step === 2) return type === 'personality' ? true : !!editor.contentId;
        if (step === 3) return !!String(editor.name || '').trim() && (editor.required === true || editor.required === false);
        if (step === 4) return editor.selectedPeople.size > 0;
        if (step === 5) {
            if (!editor.startAt || !editor.endAt) return false;
            const duration = Number(editor.durationMin);
            if (type !== 'personality') {
                const pass = Number(editor.passPercent);
                if (!Number.isFinite(pass) || pass < 0 || pass > 100) return false;
            }
            if (!Number.isFinite(duration) || duration <= 0) return false;
            const minAns = editor.minAnswerMin === '' || editor.minAnswerMin == null ? 0 : Number(editor.minAnswerMin);
            if (!Number.isFinite(minAns) || minAns < 0 || minAns > 300) return false;
            if (Number.isFinite(duration) && minAns > duration) return false;
            if (editor.lateEnabled === true) {
                const late = Number(editor.lateForbidMin);
                if (!Number.isFinite(late) || late <= 0) return false;
            }
            if (String(editor.remindMode || 'none') === 'before_end') {
                const h = Number(editor.remindBeforeHours);
                if (!Number.isFinite(h) || h <= 0) return false;
            }
            if (type !== 'personality') {
                if (String(editor.blankScoringMode || 'subjective') === 'objective' && String(editor.blankMatchMode || 'exact') === 'smart') {
                    if (editor.blankSmartIgnoreCase !== true && editor.blankSmartIgnoreSymbol !== true) return false;
                }
            }
            if (maxA > 1) return !!editor.attemptStrategy;
            return true;
        }
        if (step === 6) {
            if (type === 'personality') return true;
            const gradersOk = editor.graders instanceof Set && editor.graders.size > 0;
            const timeOk = String(editor.markingTimeLimit || '').trim() === 'after_end' || String(editor.markingTimeLimit || '').trim() === 'anytime';
            return gradersOk && timeOk;
        }
        return true;
    };

    const validateEditorAll = () => validateEditorStep(2) && validateEditorStep(3) && validateEditorStep(4) && validateEditorStep(5) && validateEditorStep(6);

    const buildPublishScopeRulesFromPeople = (people) => {
        const arr = Array.isArray(people) ? people : [];
        return arr
            .map(p => String(p?.id || '').trim())
            .filter(Boolean)
            .sort()
            .map(uid => ({ ruleType: 'user', refKey: uid }));
    };

    const upsertAssessmentFromEditor = async (publish) => {
        if (!editor) return null;
        const id = `am-${Date.now()}`;
        const type = editor.type || 'job';
        const required = editor.required === true;
        const maxAttempts = Number(editor.maxAttempts || 1) || 1;
        const attemptStrategy = editor.attemptStrategy || 'last';
        await ensureOrgTreeFromBackend();
        const people = Array.from(editor.selectedPeople)
            .map((pid) => {
                const p = orgPeopleById.get(String(pid));
                if (!p) return null;
                return { id: p.id, name: p.name, code: p.code, className: p.className, majorName: p.majorName, status: 'not_started' };
            })
            .filter(Boolean);
        const startAt = editor.startAt ? String(editor.startAt).replace('T', ' ') : '';
        const endAt = editor.endAt ? String(editor.endAt).replace('T', ' ') : '';
        const name = String(editor.name || '').trim();

        const runStatus = publish ? 'not_started' : 'draft';

        const pickPaperMeta = (paperId) => {
            const pid = String(paperId || '');
            const all = (paperOptionsLoaded ? paperOptionsJob.concat(paperOptionsRegular) : []);
            const hit = all.find(x => String(x?.id || '') === pid) || null;
            return { id: pid, name: String(hit?.name || '') };
        };

        const content = (() => {
            if (type === 'personality') return { testType: 'personality', testId: 'personality-001', testName: '性格测评测试' };
            const paperMeta = pickPaperMeta(editor.contentId || '');
            return { testType: type, testId: paperMeta.id, testName: paperMeta.name || '试卷', paperId: paperMeta.id };
        })();

        const detectNeedMarking = async () => {
            if (type === 'personality') return false;
            const pid = String(content.paperId || content.testId || '').trim();
            if (!pid) return true;
            try {
                const paper = await apiRequest(`/api/papers/${encodeURIComponent(pid)}`);
                const tmPaper = window.QuestionSchemaAdapter?.paperToMarkingPaper?.(paper) || null;
                const qs = Array.isArray(tmPaper?.questions) ? tmPaper.questions : [];
                return qs.some(q => !['single', 'multi', 'judge', 'blank'].includes(String(q?.type || '')));
            } catch {
                return true;
            }
        };

        const needMarking = await detectNeedMarking();
        const it = {
            id,
            name,
            type,
            required,
            runStatus,
            scoreStatus: 'unpublished',
            status: runStatus,
            startAt,
            endAt,
            maxAttempts,
            attemptStrategy,
            viewPolicy: editor.viewPolicy || 'after_publish',
            questionOrder: editor.questionOrder || 'fixed',
            optionOrder: editor.optionOrder || 'fixed',
            passPercent: Number(editor.passPercent) || 60,
            durationMin: Number(editor.durationMin) || 15,
            minAnswerMin: editor.minAnswerMin === '' || editor.minAnswerMin == null ? 0 : (Number(editor.minAnswerMin) || 0),
            lateEnabled: editor.lateEnabled === true,
            lateForbidMin: editor.lateEnabled === true ? (Number(editor.lateForbidMin) || 10) : 0,
            remindMode: String(editor.remindMode || 'none'),
            remindBeforeHours: String(editor.remindMode || 'none') === 'before_end' ? (Number(editor.remindBeforeHours) || 24) : 0,
            scoring: type === 'personality' ? null : {
                blankScoringMode: String(editor.blankScoringMode || 'subjective'),
                blankMatchMode: String(editor.blankScoringMode || 'subjective') === 'objective' ? String(editor.blankMatchMode || 'exact') : '',
                blankSmartIgnoreCase: String(editor.blankScoringMode || 'subjective') === 'objective' && String(editor.blankMatchMode || 'exact') === 'smart' ? (editor.blankSmartIgnoreCase === true) : false,
                blankSmartIgnoreSymbol: String(editor.blankScoringMode || 'subjective') === 'objective' && String(editor.blankMatchMode || 'exact') === 'smart' ? (editor.blankSmartIgnoreSymbol === true) : false
            },
            markingTimeLimit: type === 'personality' ? '' : String(editor.markingTimeLimit || 'after_end'),
            markingMode: 'manual',
            graders: editor.graders instanceof Set ? Array.from(editor.graders) : [],
            content,
            needMarking,
            markingCompleted: type === 'personality' ? true : !needMarking,
            createdAt: fmtNow(),
            people
        };
        normalizeAssessmentItem(it);

        // 优先写入后端：保证“测评管理”可源头验收（刷新后仍存在）
        try {
            await apiRequest('/api/assessments/upsert', {
                method: 'POST',
                body: JSON.stringify({
                    id: it.id,
                    name: it.name,
                    type: it.type,
                    required: it.required,
                    scope: 'class',
                    status: it.runStatus,
                    testType: String(it?.content?.testType || ''),
                    testId: String(it?.content?.paperId || it?.content?.testId || ''),
                    testName: String(it?.content?.testName || ''),
                    startAt: it.startAt,
                    endAt: it.endAt,
                    needMarking: it.needMarking,
                    participants: it.people,
                    raw: it
                })
            });
            try {
                const rules = (Array.isArray(editor.selectedScopeRules) && editor.selectedScopeRules.length)
                    ? editor.selectedScopeRules
                    : buildPublishScopeRulesFromPeople(it.people);
                if (rules.length) {
                    await apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}/publish-scope`, {
                        method: 'POST',
                        body: JSON.stringify({ rules })
                    });
                }
            } catch (e) {
                showToast(`已保存测评，但发布范围同步失败：${e?.message || e}`, 'warning');
            }
            await refreshAssessmentsFromBackend({ keepActive: false });
        } catch (e) {
            // 后端不可用时，保留原型可用性：落到 sessionStorage 演示数据中
            items.unshift(it);
            persist();
            showToast(`已保存到本地，但后端同步失败：${e?.message || e}`, 'warning');
        }
        return it;
    };

    const buildOrgTree = () => {
        const byClass = new Map();
        demoPeople.forEach(p => {
            const cls = String(p.className || '未分班');
            if (!byClass.has(cls)) byClass.set(cls, []);
            byClass.get(cls).push(p);
        });

        const nodes = [
            { id: 'college-it', name: '信息工程学院', children: [] },
            { id: 'college-econ', name: '经济管理学院', children: [] }
        ];

        const majors = new Map();
        const getMajorNode = (collegeId, majorId, majorName) => {
            const key = `${collegeId}:${majorId}`;
            if (majors.has(key)) return majors.get(key);
            const node = { id: majorId, name: majorName, children: [] };
            majors.set(key, node);
            const college = nodes.find(n => n.id === collegeId);
            if (college) college.children.push(node);
            return node;
        };

        const classToMajor = (cls) => {
            if (cls.includes('计应')) return { collegeId: 'college-it', majorId: 'major-se', majorName: '软件工程' };
            if (cls.includes('大数据')) return { collegeId: 'college-it', majorId: 'major-bd', majorName: '大数据技术' };
            return { collegeId: 'college-econ', majorId: 'major-ecom', majorName: '电子商务' };
        };

        Array.from(byClass.entries()).forEach(([cls, people]) => {
            const { collegeId, majorId, majorName } = classToMajor(cls);
            const major = getMajorNode(collegeId, majorId, majorName);
            major.children.push({
                id: `class:${cls}`,
                name: cls,
                people: people.map((p, idx) => ({
                    id: p.id,
                    name: p.name,
                    className: p.className,
                    code: `2026${String(idx + 1).padStart(4, '0')}`
                }))
            });
        });

        return nodes;
    };

    let orgTree = buildOrgTree();
    let orgGroupToPeople = new Map();
    let orgGroupMeta = new Map();
    let orgAllPeople = new Set(demoPeople.map(p => p.id));
    let orgPeopleById = new Map(demoPeople.map(p => [String(p.id), { id: String(p.id), name: p.name, className: p.className, majorName: p.majorName, code: p.code }]));
    let orgBackendReady = false;

    const normalizeBackendOrgTree = (nodes) => {
        const walk = (node) => {
            const kids = Array.isArray(node?.children) ? node.children : [];
            const personKids = kids.filter(ch => String(ch?.type || '') === 'person');
            const nonPersonKids = kids.filter(ch => String(ch?.type || '') !== 'person');
            const out = { id: String(node?.id || ''), name: String(node?.name || ''), children: [] };
            if (personKids.length) {
                out.people = personKids.map(p => ({
                    id: String(p?.id || ''),
                    name: String(p?.name || ''),
                    className: String(p?.className || ''),
                    majorName: String(p?.majorName || p?.major || ''),
                    code: String(p?.studentId || p?.code || '')
                })).filter(p => p.id);
                delete out.children;
                return out;
            }
            out.children = nonPersonKids.map(walk).filter(n => n && n.id);
            return out;
        };
        return (Array.isArray(nodes) ? nodes : []).map(walk).filter(n => n && n.id);
    };

    const indexOrgTree = () => {
        const collectIds = (node) => {
            if (!node) return [];
            if (Array.isArray(node.people)) return node.people.map(p => String(p.id));
            if (Array.isArray(node.children)) return node.children.flatMap(collectIds);
            return [];
        };
        const nextGroupToPeople = new Map();
        const nextGroupMeta = new Map();
        const nextAll = new Set();
        const nextPeopleById = new Map();
        const parseGroup = (pathId) => {
            const seg = String(pathId || '').split('/').pop() || '';
            const m1 = /^college-(\d+)$/.exec(seg);
            if (m1) return { type: 'college', refId: Number(m1[1]) };
            const m2 = /^major-(\d+)$/.exec(seg);
            if (m2) return { type: 'major', refId: Number(m2[1]) };
            const m3 = /^class-(\d+)$/.exec(seg);
            if (m3) return { type: 'class', refId: Number(m3[1]) };
            return null;
        };
        const walk = (node, pathPrefix) => {
            const id = pathPrefix ? `${pathPrefix}/${node.id}` : node.id;
            const ids = collectIds(node);
            nextGroupToPeople.set(id, ids);
            const meta = parseGroup(id);
            if (meta && Number.isFinite(meta.refId)) nextGroupMeta.set(id, meta);
            ids.forEach(pid => nextAll.add(pid));
            if (Array.isArray(node.people)) {
                node.people.forEach(p => {
                    const pid = String(p?.id || '');
                    if (!pid) return;
                    nextPeopleById.set(pid, {
                        id: pid,
                        name: String(p?.name || ''),
                        className: String(p?.className || ''),
                        majorName: String(p?.majorName || ''),
                        code: String(p?.code || '')
                    });
                });
            }
            if (Array.isArray(node.children)) node.children.forEach(ch => walk(ch, id));
        };
        (orgTree || []).forEach(n => walk(n, ''));
        orgGroupToPeople = nextGroupToPeople;
        orgGroupMeta = nextGroupMeta;
        orgAllPeople = nextAll;
        orgPeopleById = nextPeopleById.size ? nextPeopleById : orgPeopleById;
    };
    indexOrgTree();

    const ensureOrgTreeFromBackend = async () => {
        if (orgBackendReady) return;
        try {
            // 需求文档 5.1.1.25：测评参与人选人默认只允许选择学生（role=student）。
            const raw = await apiRequest('/api/org/tree?role=student');
            const nextTree = normalizeBackendOrgTree(raw);
            if (nextTree.length) {
                orgTree = nextTree;
                orgBackendReady = true;
                indexOrgTree();
            }
        } catch {
        }
    };

    const createOrgPickerModal = (els) => {
        const modalEl = els?.modalEl;
        const treeEl = els?.treeEl;
        const searchEl = els?.searchEl;
        const closeEl = els?.closeEl;
        const cancelEl = els?.cancelEl;
        const confirmEl = els?.confirmEl;
        const selectAllEl = els?.selectAllEl;
        const invertEl = els?.invertEl;
        const selectedEl = els?.selectedEl;

        let treeData = [];
        let groupToPeople = new Map();
        let allPeople = new Set();
        let selection = new Set();
        let disabled = new Set();
        let query = '';
        let onConfirm = null;

        const collectIds = (node) => {
            if (!node) return [];
            if (Array.isArray(node.people)) return node.people.map(p => String(p.id));
            if (Array.isArray(node.children)) return node.children.flatMap(collectIds);
            return [];
        };

        const indexTree = () => {
            groupToPeople = new Map();
            allPeople = new Set();
            const walk = (node, pathPrefix) => {
                const id = pathPrefix ? `${pathPrefix}/${node.id}` : node.id;
                const ids = collectIds(node);
                groupToPeople.set(id, ids);
                ids.forEach(pid => allPeople.add(pid));
                if (Array.isArray(node.children)) node.children.forEach(ch => walk(ch, id));
            };
            (treeData || []).forEach(n => walk(n, ''));
        };

        const renderSelected = () => {
            if (!selectedEl) return;
            const total = selection.size + disabled.size;
            selectedEl.textContent = `已选择 ${total} 人`;
        };

        const renderTree = () => {
            if (!treeEl) return;
            const q = String(query || '').trim();
            const matchText = (txt) => !q || String(txt || '').includes(q);

            const renderNode = (node, pathPrefix) => {
                const id = pathPrefix ? `${pathPrefix}/${node.id}` : node.id;
                const ids = groupToPeople.get(id) || [];
                const total = ids.length;
                const disabledInGroup = ids.filter(pid => disabled.has(pid)).length;
                const enabledIds = ids.filter(pid => !disabled.has(pid));
                const selectedEnabled = enabledIds.filter(pid => selection.has(pid)).length;
                const shownSelected = selectedEnabled + disabledInGroup;

                if (Array.isArray(node.people)) {
                    const people = node.people.filter(p => matchText(`${p.className || ''}${p.name || ''}${p.code || ''}`));
                    if (q && !people.length && !matchText(node.name)) return '';
                    return `
                        <details class="am-org-node" open>
                            <summary class="am-org-row ${enabledIds.length ? '' : 'disabled'}" data-org-kind="group" data-org-id="${id}">
                                <div class="am-org-left">
                                    <span class="am-org-arrow"><i class="ri-arrow-right-s-line"></i></span>
                                    <input type="checkbox" data-org-kind="group" data-org-id="${id}" ${enabledIds.length ? '' : 'disabled'}>
                                    <span class="am-org-name">${node.name}</span>
                                </div>
                                <span class="am-org-count">${shownSelected}/${total}</span>
                            </summary>
                            <div class="am-org-children">
                                ${people.map(p => `
                                    <div class="am-org-person ${disabled.has(String(p.id)) ? 'disabled' : ''}">
                                        <div class="am-org-left">
                                            <span class="am-org-arrow"></span>
                                            <input type="checkbox" data-org-kind="person" data-org-id="${String(p.id)}" ${disabled.has(String(p.id)) ? 'disabled' : ''}>
                                            <span class="am-org-name">${p.name}</span>
                                        </div>
                                        <span class="meta">${[p.code, p.className].filter(Boolean).join(' · ')}</span>
                                    </div>
                                `).join('')}
                            </div>
                        </details>
                    `;
                }

                const childrenHtml = (node.children || []).map(ch => renderNode(ch, id)).join('');
                if (q && !childrenHtml && !matchText(node.name)) return '';
                return `
                    <details class="am-org-node" open>
                        <summary class="am-org-row ${enabledIds.length ? '' : 'disabled'}" data-org-kind="group" data-org-id="${id}">
                            <div class="am-org-left">
                                <span class="am-org-arrow"><i class="ri-arrow-right-s-line"></i></span>
                                <input type="checkbox" data-org-kind="group" data-org-id="${id}" ${enabledIds.length ? '' : 'disabled'}>
                                <span class="am-org-name">${node.name}</span>
                            </div>
                            <span class="am-org-count">${shownSelected}/${total}</span>
                        </summary>
                        <div class="am-org-children">${childrenHtml}</div>
                    </details>
                `;
            };

            treeEl.innerHTML = (treeData || []).map(n => renderNode(n, '')).join('') || `<div style="padding:10px;color:rgba(17,17,17,.58);">无匹配人员。</div>`;

            treeEl.querySelectorAll('input[type="checkbox"][data-org-kind="person"]').forEach(cb => {
                const id = cb.getAttribute('data-org-id');
                cb.checked = selection.has(id) || disabled.has(id);
            });

            treeEl.querySelectorAll('input[type="checkbox"][data-org-kind="group"]').forEach(cb => {
                const id = cb.getAttribute('data-org-id');
                const ids = groupToPeople.get(id) || [];
                const enabledIds = ids.filter(pid => !disabled.has(pid));
                const totalEnabled = enabledIds.length;
                const selectedEnabled = enabledIds.filter(pid => selection.has(pid)).length;
                cb.checked = totalEnabled > 0 && selectedEnabled === totalEnabled;
                cb.indeterminate = selectedEnabled > 0 && selectedEnabled < totalEnabled;
            });

            renderSelected();
        };

        const close = () => {
            modalEl?.classList.add('hidden');
        };

        const open = (opts) => {
            treeData = Array.isArray(opts?.tree) ? opts.tree : [];
            selection = opts?.initialSelected instanceof Set ? new Set(opts.initialSelected) : new Set();
            disabled = opts?.disabledSelected instanceof Set ? new Set(opts.disabledSelected) : new Set();
            onConfirm = typeof opts?.onConfirm === 'function' ? opts.onConfirm : null;
            query = '';
            if (searchEl) searchEl.value = '';
            indexTree();
            renderTree();
            modalEl?.classList.remove('hidden');
        };

        closeEl?.addEventListener('click', close);
        cancelEl?.addEventListener('click', close);
        modalEl?.addEventListener('click', (e) => { if (e.target === modalEl) close(); });
        searchEl?.addEventListener('input', (e) => {
            query = e.target.value || '';
            renderTree();
        });
        selectAllEl?.addEventListener('click', () => {
            const enabledAll = new Set(Array.from(allPeople).filter(id => !disabled.has(id)));
            selection = enabledAll;
            renderTree();
        });
        invertEl?.addEventListener('click', () => {
            const enabledAll = new Set(Array.from(allPeople).filter(id => !disabled.has(id)));
            const next = new Set();
            enabledAll.forEach(id => { if (!selection.has(id)) next.add(id); });
            selection = next;
            renderTree();
        });
        treeEl?.addEventListener('change', (e) => {
            const t = e.target;
            if (!t || t.type !== 'checkbox') return;
            const kind = t.getAttribute('data-org-kind');
            const id = t.getAttribute('data-org-id');
            if (!kind || !id) return;
            if (kind === 'person') {
                if (disabled.has(id)) return;
                if (t.checked) selection.add(id);
                else selection.delete(id);
            }
            if (kind === 'group') {
                const ids = (groupToPeople.get(id) || []).filter(pid => !disabled.has(pid));
                if (t.checked) ids.forEach(pid => selection.add(pid));
                else ids.forEach(pid => selection.delete(pid));
            }
            renderTree();
        });
        confirmEl?.addEventListener('click', () => {
            const result = new Set(selection);
            disabled.forEach(id => result.add(id));
            close();
            if (onConfirm) onConfirm(result);
        });

        return { open, close };
    };

    const buildGraderOrgTree = () => {
        if (graderBackendReady && Array.isArray(graderOrgTree) && graderOrgTree.length) return graderOrgTree;
        const byDept = new Map();
        demoGraders.forEach(p => {
            const dept = String(p.className || '未分组');
            if (!byDept.has(dept)) byDept.set(dept, []);
            byDept.get(dept).push(p);
        });
        return [
            {
                id: 'graders',
                name: '阅卷人',
                children: Array.from(byDept.entries()).map(([dept, people]) => ({
                    id: `dept:${dept}`,
                    name: dept,
                    people: people.map(p => ({ id: p.id, name: p.name, className: p.className, code: p.code }))
                }))
            }
        ];
    };

    let graderBackendReady = false;
    let graderOrgTree = [];
    const ensureGraderOrgTreeFromBackend = async () => {
        if (graderBackendReady) return;
        try {
            // 需求文档 5.1.1.13：阅卷人选择默认只展示教师（role=teacher）。
            const raw = await apiRequest('/api/org/tree?role=teacher');
            const nextTree = normalizeBackendOrgTree(raw);
            if (nextTree.length) {
                graderOrgTree = nextTree;
                graderBackendReady = true;
            }
        } catch {
        }
    };

    const graderPicker = createOrgPickerModal({
        modalEl: graderModal,
        treeEl: graderTree,
        searchEl: graderSearch,
        closeEl: graderClose,
        cancelEl: graderCancel,
        confirmEl: graderConfirm,
        selectAllEl: graderSelectAll,
        invertEl: graderInvert,
        selectedEl: graderSelected
    });

    let editorPeopleSelection = new Set();
    let editorPeopleGroupSelection = new Set();
    let editorPeoplePersonSelection = new Set();
    let editorPeopleQuery = '';
    let orgDisabledPeople = new Set();
    let orgConfirm = null;
    let orgEnabledAllPeople = new Set(orgAllPeople);

    const computeEffectivePeopleSelection = () => {
        const out = new Set(orgDisabledPeople);
        editorPeoplePersonSelection.forEach(id => out.add(id));
        editorPeopleGroupSelection.forEach((gid) => {
            const ids = (orgGroupToPeople.get(gid) || []).map(String).filter(Boolean);
            ids.forEach(pid => out.add(pid));
        });
        return out;
    };

    const computeCoveredByGroup = () => {
        const covered = new Set();
        editorPeopleGroupSelection.forEach((gid) => {
            const ids = (orgGroupToPeople.get(gid) || []).map(String).filter(Boolean);
            ids.forEach(pid => covered.add(pid));
        });
        return covered;
    };

    const buildScopeRulesFromExplicitSelection = () => {
        const rules = [];
        editorPeopleGroupSelection.forEach((gid) => {
            const meta = orgGroupMeta.get(gid);
            if (!meta) return;
            const t = String(meta.type || '');
            const rid = Number(meta.refId);
            if (!t || !Number.isFinite(rid)) return;
            rules.push({ ruleType: t, refId: rid });
        });
        const covered = computeCoveredByGroup();
        const userIds = new Set(orgDisabledPeople);
        editorPeoplePersonSelection.forEach(id => userIds.add(id));
        Array.from(userIds).filter(id => !covered.has(id)).sort().forEach((uid) => rules.push({ ruleType: 'user', refKey: uid }));
        return rules;
    };

    const scopeRulesKey = (rules) => {
        const arr = Array.isArray(rules) ? rules : [];
        return arr
            .map(r => `${String(r?.ruleType || '')}:${r?.refId != null ? String(r.refId) : ''}:${r?.refKey != null ? String(r.refKey) : ''}`)
            .sort()
            .join('|');
    };

    const renderEditorPeopleSelected = () => {
        const total = computeEffectivePeopleSelection().size;
        const rules = buildScopeRulesFromExplicitSelection();
        const cnt = { college: 0, major: 0, class: 0, user: 0 };
        (rules || []).forEach(r => {
            const t = String(r?.ruleType || '');
            if (t === 'college') cnt.college += 1;
            else if (t === 'major') cnt.major += 1;
            else if (t === 'class') cnt.class += 1;
            else if (t === 'user') cnt.user += 1;
        });
        const preview = `将生成规则：学院 ${cnt.college} · 专业 ${cnt.major} · 班级 ${cnt.class} · 个人 ${cnt.user}`;
        if (editorPeopleSelectedCount && editorPeopleRulePreview) {
            editorPeopleSelectedCount.textContent = `已选择 ${total} 人`;
            editorPeopleRulePreview.textContent = preview;
        } else if (editorPeopleSelected) {
            editorPeopleSelected.textContent = `已选择 ${total} 人，${preview}`;
        }
    };

    const renderEditorPeopleTree = () => {
        const q = String(editorPeopleQuery || '').trim();
        const matchText = (txt) => !q || String(txt || '').includes(q);

        const renderNode = (node, pathPrefix) => {
            const id = pathPrefix ? `${pathPrefix}/${node.id}` : node.id;
            const ids = orgGroupToPeople.get(id) || [];
            const total = ids.length;
            const disabledInGroup = ids.filter(pid => orgDisabledPeople.has(pid)).length;
            const enabledIds = ids.filter(pid => !orgDisabledPeople.has(pid));
            const effective = computeEffectivePeopleSelection();
            const selectedEnabled = enabledIds.filter(pid => effective.has(pid)).length;
            const shownSelected = selectedEnabled + disabledInGroup;

            if (Array.isArray(node.people)) {
                const people = node.people.filter(p => matchText(`${p.className}${p.name}${p.code}`));
                if (q && !people.length && !matchText(node.name)) return '';
                return `
                    <details class="am-org-node" open>
                        <summary class="am-org-row ${enabledIds.length ? '' : 'disabled'}" data-org-kind="group" data-org-id="${id}">
                            <div class="am-org-left">
                                <span class="am-org-arrow"><i class="ri-arrow-right-s-line"></i></span>
                                <input type="checkbox" data-org-kind="group" data-org-id="${id}" ${enabledIds.length ? '' : 'disabled'}>
                                <span class="am-org-name">${node.name}</span>
                            </div>
                            <span class="am-org-count">${shownSelected}/${total}</span>
                        </summary>
                        <div class="am-org-children">
                            ${people.map(p => `
                                <div class="am-org-person ${orgDisabledPeople.has(p.id) ? 'disabled' : ''}">
                                    <div class="am-org-left">
                                        <span class="am-org-arrow"></span>
                                        <input type="checkbox" data-org-kind="person" data-org-id="${p.id}" ${orgDisabledPeople.has(p.id) ? 'disabled' : ''}>
                                        <span class="am-org-name">${p.name}</span>
                                    </div>
                                    <span class="meta">${p.code} · ${p.className}</span>
                                </div>
                            `).join('')}
                        </div>
                    </details>
                `;
            }

            const childrenHtml = (node.children || []).map(ch => renderNode(ch, id)).join('');
            if (q && !childrenHtml && !matchText(node.name)) return '';
            const openAttr = q ? 'open' : 'open';
            return `
                <details class="am-org-node" ${openAttr}>
                    <summary class="am-org-row ${enabledIds.length ? '' : 'disabled'}" data-org-kind="group" data-org-id="${id}">
                        <div class="am-org-left">
                            <span class="am-org-arrow"><i class="ri-arrow-right-s-line"></i></span>
                            <input type="checkbox" data-org-kind="group" data-org-id="${id}" ${enabledIds.length ? '' : 'disabled'}>
                            <span class="am-org-name">${node.name}</span>
                        </div>
                        <span class="am-org-count">${shownSelected}/${total}</span>
                    </summary>
                    <div class="am-org-children">${childrenHtml}</div>
                </details>
            `;
        };

        editorPeopleTree.innerHTML = orgTree.map(n => renderNode(n, '')).join('') || `<div style="padding:10px;color:rgba(17,17,17,.58);">无匹配人员。</div>`;

        const effective = computeEffectivePeopleSelection();
        editorPeopleTree.querySelectorAll('input[type="checkbox"][data-org-kind="person"]').forEach(cb => {
            const id = cb.getAttribute('data-org-id');
            cb.checked = effective.has(id);
        });

        editorPeopleTree.querySelectorAll('input[type="checkbox"][data-org-kind="group"]').forEach(cb => {
            const id = cb.getAttribute('data-org-id');
            const ids = orgGroupToPeople.get(id) || [];
            const enabledIds = ids.filter(pid => !orgDisabledPeople.has(pid));
            const totalEnabled = enabledIds.length;
            if (editorPeopleGroupSelection.has(id)) {
                cb.checked = true;
                cb.indeterminate = false;
            } else {
                const selectedEnabled = enabledIds.filter(pid => effective.has(pid)).length;
                cb.checked = false;
                cb.indeterminate = selectedEnabled > 0 && selectedEnabled < totalEnabled;
            }
        });

        renderEditorPeopleSelected();
    };

    const closeEditorPeopleModal = () => {
        editorPeopleModal.classList.add('hidden');
    };

    const openOrgPeopleModal = async (opts) => {
        await ensureOrgTreeFromBackend();
        const initialSelected = opts?.initialSelected instanceof Set ? opts.initialSelected : new Set();
        const disabledSelected = opts?.disabledSelected instanceof Set ? opts.disabledSelected : new Set();
        orgConfirm = typeof opts?.onConfirm === 'function' ? opts.onConfirm : null;
        orgDisabledPeople = new Set(disabledSelected);
        editorPeopleGroupSelection = new Set();
        editorPeoplePersonSelection = new Set(initialSelected);
        editorPeopleSelection = computeEffectivePeopleSelection();
        orgEnabledAllPeople = new Set(Array.from(orgAllPeople).filter(id => !orgDisabledPeople.has(id)));
        editorPeopleQuery = '';
        editorPeopleSearch.value = '';
        renderEditorPeopleTree();
        editorPeopleModal.classList.remove('hidden');
    };

    editorCancel.addEventListener('click', () => {
        editor = null;
        showList();
    });

    editorPeopleClose.addEventListener('click', () => closeEditorPeopleModal());
    editorPeopleCancel.addEventListener('click', () => closeEditorPeopleModal());
    editorPeopleModal.addEventListener('click', (e) => { if (e.target === editorPeopleModal) closeEditorPeopleModal(); });
    editorPeopleSearch.addEventListener('input', (e) => {
        editorPeopleQuery = e.target.value || '';
        renderEditorPeopleTree();
    });
    editorPeopleSelectAll.addEventListener('click', () => {
        editorPeopleGroupSelection = new Set();
        editorPeoplePersonSelection = new Set(orgEnabledAllPeople);
        editorPeopleSelection = computeEffectivePeopleSelection();
        renderEditorPeopleTree();
    });
    editorPeopleInvert.addEventListener('click', () => {
        const effective = computeEffectivePeopleSelection();
        const next = new Set();
        orgEnabledAllPeople.forEach(id => { if (!effective.has(id)) next.add(id); });
        editorPeopleGroupSelection = new Set();
        editorPeoplePersonSelection = next;
        editorPeopleSelection = computeEffectivePeopleSelection();
        renderEditorPeopleTree();
    });
    editorPeopleTree.addEventListener('change', (e) => {
        const t = e.target;
        if (!t || t.type !== 'checkbox') return;
        const kind = t.getAttribute('data-org-kind');
        const id = t.getAttribute('data-org-id');
        if (!kind || !id) return;
        if (kind === 'person') {
            if (orgDisabledPeople.has(id)) return;
            if (t.checked) editorPeoplePersonSelection.add(id);
            else {
                if (editorPeoplePersonSelection.has(id)) editorPeoplePersonSelection.delete(id);
                const affectedGroups = Array.from(editorPeopleGroupSelection).filter(gid => (orgGroupToPeople.get(gid) || []).map(String).includes(id));
                affectedGroups.forEach((gid) => {
                    editorPeopleGroupSelection.delete(gid);
                    const members = (orgGroupToPeople.get(gid) || []).map(String).filter(Boolean).filter(pid => !orgDisabledPeople.has(pid) && pid !== id);
                    members.forEach(pid => editorPeoplePersonSelection.add(pid));
                });
            }
        }
        if (kind === 'group') {
            const isOn = t.checked === true;
            if (isOn) {
                editorPeopleGroupSelection.add(id);
                Array.from(editorPeopleGroupSelection).forEach((gid) => {
                    if (gid !== id && gid.startsWith(`${id}/`)) editorPeopleGroupSelection.delete(gid);
                });
            } else {
                editorPeopleGroupSelection.delete(id);
                Array.from(editorPeopleGroupSelection).forEach((gid) => {
                    if (gid.startsWith(`${id}/`)) editorPeopleGroupSelection.delete(gid);
                });
            }
        }
        editorPeopleSelection = computeEffectivePeopleSelection();
        renderEditorPeopleTree();
    });
    editorPeopleConfirm.addEventListener('click', () => {
        const result = computeEffectivePeopleSelection();
        const rules = buildScopeRulesFromExplicitSelection();
        closeEditorPeopleModal();
        if (orgConfirm) orgConfirm({ selectedIds: result, rules, rulesKey: scopeRulesKey(rules) });
    });

    editorPanel.addEventListener('click', async (e) => {
        if (!editor) return;
        const advToggle = e.target.closest?.('#am-edit-advanced-toggle');
        if (advToggle) {
            editor.advancedOpen = editor.advancedOpen !== true;
            renderEditor();
            return;
        }
        const openBtn = e.target.closest?.('#am-edit-people-open');
        if (openBtn) {
            await openOrgPeopleModal({
                initialSelected: editor.selectedPeople,
                disabledSelected: new Set(),
                onConfirm: (payload) => {
                    const selected = payload?.selectedIds instanceof Set ? payload.selectedIds : new Set();
                    const rules = Array.isArray(payload?.rules) ? payload.rules : [];
                    editor.selectedPeople = new Set(selected);
                    editor.selectedScopeRules = rules;
                    renderEditor();
                }
            });
        }
        const graderBtn = e.target.closest?.('#am-edit-grader-open');
        if (graderBtn) {
            await ensureGraderOrgTreeFromBackend();
            graderPicker.open({
                tree: buildGraderOrgTree(),
                initialSelected: editor.graders instanceof Set ? editor.graders : new Set(),
                disabledSelected: new Set(),
                onConfirm: (selected) => {
                    editor.graders = new Set(selected);
                    renderEditor();
                }
            });
        }
    });

    editorPanel.addEventListener('input', (e) => {
        if (!editor) return;
        const t = e.target;
        if (!t) return;
        if (t.id === 'am-edit-name-input') editor.name = t.value || '';
        if (t.id === 'am-edit-start-at') editor.startAt = t.value || '';
        if (t.id === 'am-edit-end-at') editor.endAt = t.value || '';
        if (t.id === 'am-edit-duration-min') editor.durationMin = t.value === '' ? '' : Number(t.value);
        if (t.id === 'am-edit-pass-percent') editor.passPercent = t.value === '' ? '' : Number(t.value);
        if (t.id === 'am-edit-late-min') editor.lateForbidMin = t.value === '' ? '' : Number(t.value);
        if (t.id === 'am-edit-min-answer-min') editor.minAnswerMin = t.value === '' ? '' : Number(t.value);
        if (t.id === 'am-edit-remind-hours') editor.remindBeforeHours = t.value === '' ? '' : Number(t.value);
        if (t.id === 'am-edit-max-attempts') {
            const prev = Number(editor.maxAttempts || 1) || 1;
            const v = Number(t.value || 1) || 1;
            const next = Math.max(1, Math.min(5, v));
            editor.maxAttempts = next;
            if (String(t.value || '') !== String(next)) t.value = String(next);
            const prevIsSingle = prev <= 1;
            const nextIsSingle = next <= 1;
            if (prevIsSingle !== nextIsSingle) {
                if (nextIsSingle) editor.attemptStrategy = 'last';
                else editor.attemptStrategy = editor.type === 'personality' ? 'last' : '';
                renderEditor();
                return;
            }
            if (nextIsSingle) editor.attemptStrategy = 'last';
        }
        refreshEditorActions();
    });

    editorPanel.addEventListener('change', (e) => {
        if (!editor) return;
        const t = e.target;
        if (!t) return;
        if (t.name === 'am-edit-type') {
            resetEditor(t.value || '');
            renderEditor();
            return;
        }
        if (t.id === 'am-edit-content-select') editor.contentId = t.value || '';
        if (t.name === 'am-edit-required') editor.required = t.value === 'required';
        if (t.name === 'am-edit-score-rule') editor.attemptStrategy = t.value || '';
        if (t.name === 'am-edit-view-policy') editor.viewPolicy = t.value || 'after_publish';
        if (t.name === 'am-edit-question-order') editor.questionOrder = t.value || 'fixed';
        if (t.name === 'am-edit-option-order') editor.optionOrder = t.value || 'fixed';
        if (t.name === 'am-edit-remind-mode') {
            editor.remindMode = t.value || 'none';
            renderEditor();
            return;
        }
        if (t.name === 'am-edit-blank-scoring') {
            editor.blankScoringMode = t.value || 'subjective';
            if (editor.blankScoringMode === 'objective' && !editor.blankMatchMode) editor.blankMatchMode = 'exact';
            renderEditor();
            return;
        }
        if (t.name === 'am-edit-blank-match-mode') {
            editor.blankMatchMode = t.value || 'exact';
            renderEditor();
            return;
        }
        if (t.id === 'am-edit-blank-smart-ignore-case') editor.blankSmartIgnoreCase = t.checked === true;
        if (t.id === 'am-edit-blank-smart-ignore-symbol') editor.blankSmartIgnoreSymbol = t.checked === true;
        if (t.name === 'am-edit-marking-time') editor.markingTimeLimit = t.value || 'after_end';
        if (t.id === 'am-edit-late-enabled') {
            editor.lateEnabled = t.checked === true;
            if (editor.lateEnabled === true && (!Number.isFinite(Number(editor.lateForbidMin)) || Number(editor.lateForbidMin) <= 0)) editor.lateForbidMin = 10;
            renderEditor();
            return;
        }
        if (t.name === 'am-edit-marking-mode') editor.markingMode = t.value || 'manual';
        refreshEditorActions();
    });

    editorPublish.addEventListener('click', async () => {
        if (!editor) return;
        if (!validateEditorAll()) return;
        const it = await upsertAssessmentFromEditor(true);
        editor = null;
        showDetail(it?.id);
        if (it) openPublishSuccess(buildAssessmentRunUrl(it));
    });

    detailBack?.addEventListener('click', () => showList());
    detailRemind?.addEventListener('click', () => { });

    addPeopleBtn?.addEventListener('click', async () => {
        const it = getItemById(activeId);
        if (!it || it.status !== 'not_started') return;
        const exists = new Set((it.people || []).map(p => p.id));
        await openOrgPeopleModal({
            initialSelected: new Set(),
            disabledSelected: exists,
            onConfirm: async (payload) => {
                const selected = payload?.selectedIds instanceof Set ? payload.selectedIds : new Set();
                const rulesFromPick = Array.isArray(payload?.rules) ? payload.rules : [];
                const addIds = Array.from(selected).filter(id => !exists.has(id));
                const toAdd = addIds.map((id) => {
                    const p = orgPeopleById.get(String(id));
                    if (!p) return null;
                    return { id: p.id, name: p.name, code: p.code, className: p.className, majorName: p.majorName, status: 'not_started' };
                }).filter(Boolean);
                toAdd.forEach(p => { it.people.push({ ...p, status: 'not_started' }); });
                if (rulesFromPick.length) {
                    it._publishScopeRules = rulesFromPick;
                    it._publishScopeRulesKey = scopeRulesKey(rulesFromPick);
                } else {
                    it._publishScopeRules = null;
                    it._publishScopeRulesKey = '';
                }
                // 参与人变更写入后端：保证刷新后仍可复现
                try {
                    await apiRequest('/api/assessments/upsert', {
                        method: 'POST',
                        body: JSON.stringify({
                            id: it.id,
                            name: it.name,
                            type: it.type,
                            required: it.required === true,
                            scope: 'class',
                            status: it.runStatus || it.status,
                            testType: String(it?.content?.testType || ''),
                            testId: String(it?.content?.paperId || it?.content?.testId || ''),
                            testName: String(it?.content?.testName || ''),
                            startAt: it.startAt || '',
                            endAt: it.endAt || '',
                            needMarking: it.needMarking === true,
                            participants: it.people || [],
                            raw: it
                        })
                    });
                    try {
                        const rules = (Array.isArray(it._publishScopeRules) && it._publishScopeRules.length)
                            ? it._publishScopeRules
                            : buildPublishScopeRulesFromPeople(it.people);
                        if (rules.length) {
                            await apiRequest(`/api/assessments/${encodeURIComponent(String(it.id))}/publish-scope`, {
                                method: 'POST',
                                body: JSON.stringify({ rules })
                            });
                            it._publishScopeRulesKeyLastSynced = scopeRulesKey(rules);
                        }
                    } catch (e2) {
                        showToast(`发布范围同步失败：${e2?.message || e2}`, 'warning');
                    }
                    await refreshAssessmentsFromBackend({ keepActive: true });
                } catch (e) {
                    persist();
                    renderParticipants(it);
                    renderList();
                    showToast(`已保存到本地，但后端同步失败：${e?.message || e}`, 'warning');
                }
            }
        });
    });

    showList();
}

function initTeacherMarking() {
    const view = document.getElementById('view-teacher-marking');
    if (!view) return;
    if (view.getAttribute('data-inited') === '1') return;
    view.setAttribute('data-inited', '1');

    const listPanel = document.getElementById('tm-list-panel');
    const tableBody = document.getElementById('tm-table-body');
    const searchInput = document.getElementById('tm-search-input');
    const searchBtn = document.getElementById('tm-search-btn');
    const filterStatus = document.getElementById('tm-filter-status');
    const filterType = document.getElementById('tm-filter-type');
    const filterDateStart = document.getElementById('tm-filter-date-start');
    const filterDateEnd = document.getElementById('tm-filter-date-end');
    const resetBtn = document.getElementById('tm-reset-btn');

    const detailPanel = document.getElementById('tm-detail-panel');
    const detailTitle = document.getElementById('tm-detail-title');
    const detailMeta = document.getElementById('tm-detail-meta');
    const detailInfo = document.getElementById('tm-detail-info');
    const detailBack = document.getElementById('tm-detail-back');
    const detailBody = document.getElementById('tm-detail-body');
    const detailSearchInput = document.getElementById('tm-detail-search-input');
    const detailSearchBtn = document.getElementById('tm-detail-search-btn');
    const detailResetBtn = document.getElementById('tm-detail-reset-btn');
    const detailFilterStatus = document.getElementById('tm-detail-filter-status');

    const workbenchPanel = document.getElementById('tm-workbench-panel');
    const workbenchTitle = document.getElementById('tm-workbench-title');
    const workbenchMeta = document.getElementById('tm-workbench-meta');
    const workbenchBack = document.getElementById('tm-workbench-back');
    const candidateTitle = document.getElementById('tm-candidate-title');
    const candidateMeta = document.getElementById('tm-candidate-meta');
    const questionList = document.getElementById('tm-question-list');
    const objectiveCard = document.getElementById('tm-objective-card');
    const subjectiveCard = document.getElementById('tm-subjective-card');
    const finishReviewBtn = document.getElementById('tm-finish-review');
    const finishNextBtn = document.getElementById('tm-finish-next');

    const backConfirmModal = document.getElementById('tm-back-confirm-modal');
    const backConfirmBody = document.getElementById('tm-back-confirm-body');
    const backConfirmClose = document.getElementById('tm-back-confirm-close');
    const backConfirmCancel = document.getElementById('tm-back-confirm-cancel');
    const backConfirmDiscard = document.getElementById('tm-back-confirm-discard');
    const backConfirmSave = document.getElementById('tm-back-confirm-save');

    if (!listPanel || !tableBody || !searchInput || !searchBtn || !filterStatus || !filterType || !filterDateStart || !filterDateEnd || !resetBtn) return;
    if (!detailPanel || !detailTitle || !detailMeta || !detailInfo || !detailBack || !detailBody) return;
    if (!detailSearchInput || !detailSearchBtn || !detailResetBtn || !detailFilterStatus) return;
    if (!workbenchPanel || !workbenchTitle || !workbenchMeta || !workbenchBack) return;
    if (!candidateTitle || !candidateMeta || !questionList || !objectiveCard || !subjectiveCard || !finishReviewBtn || !finishNextBtn) return;
    if (!backConfirmModal || !backConfirmBody || !backConfirmClose || !backConfirmCancel || !backConfirmDiscard || !backConfirmSave) return;

    const toast = (msg, type = 'info') => window.UiDialog?.toast?.(String(msg || ''), { type });

    const API_BASE = (location.protocol === 'file:' || location.origin === 'null') ? 'http://localhost:8080' : '';
    const API_CREDENTIALS = API_BASE ? 'omit' : 'include';
    const apiRequest = async (url, options) => {
        const tokenName = String(sessionStorage.getItem('tokenName') || 'satoken').trim() || 'satoken';
        const tokenValue = String(sessionStorage.getItem('tokenValue') || '').trim();
        const headers = { 'Content-Type': 'application/json' };
        if (tokenValue) headers[tokenName] = tokenValue;
        const res = await fetch(`${API_BASE}${url}`, {
            method: 'GET',
            credentials: API_CREDENTIALS,
            headers,
            ...(options || {})
        });
        const text = await res.text();
        let json;
        try { json = JSON.parse(text); } catch { json = null; }
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        if (json && typeof json === 'object' && Object.prototype.hasOwnProperty.call(json, 'code')) {
            if (json.code === 40100) {
                const u = `login.html?returnUrl=${encodeURIComponent(location.href)}`;
                window.location.replace(u);
                throw new Error('未登录');
            }
            if (json.code !== 0) throw new Error(String(json.message || '请求失败'));
            return json.data;
        }
        return json;
    };

    const USE_BACKEND_MARKING = true;
    if (USE_BACKEND_MARKING) {
        // 真实生产模式：阅卷任务列表/阅卷详情（学生列表）完全由后端分页+筛选+排序驱动。
        const listPagerId = 'tm-list-pager';
        const detailPagerId = 'tm-detail-pager';

        const ensurePager = (panelEl, id) => {
            const existing = document.getElementById(id);
            if (existing) return existing;
            const el = document.createElement('div');
            el.id = id;
            el.style.display = 'flex';
            el.style.gap = '10px';
            el.style.alignItems = 'center';
            el.style.justifyContent = 'flex-end';
            el.style.padding = '10px 0 0';
            panelEl.appendChild(el);
            return el;
        };

        const listState = {
            q: '',
            status: 'all',
            type: 'all',
            dateStart: '',
            dateEnd: '',
            page: 1,
            pageSize: 20,
            sortKey: 'updatedAt',
            sortDir: 'desc',
            total: 0,
            items: []
        };

        const detailState0 = {
            assessmentId: '',
            q: '',
            status: 'all',
            page: 1,
            pageSize: 20,
            sortKey: 'submittedAt',
            sortDir: 'desc',
            total: 0,
            overview: null,
            items: []
        };

        let wb = {
            mode: 'mark',
            taskId: null,
            candidate: null,
            overview: null,
            paper: null,
            responses: {},
            marks: {},
            activeQuestionId: ''
        };
        const scoreSaveTimers = new Map();
        let hasUnsavedMarkChanges = false;

        const typeLabelBackend = (t) => {
            const map = { job: '岗位技能测评', regular: '常规测评', personality: '性格测评', homework: '作业' };
            return map[String(t || '')] || '岗位技能测评';
        };
        const getCurrentGraderId = () => {
            // 真实生产应从登录态/会话中获取；当前前端无统一登录模块时，先提供可配置入口。
            const v = sessionStorage.getItem('graderId') || sessionStorage.getItem('teacherId') || '';
            return String(v || 'tch-001').trim() || 'tch-001';
        };
        const statusLabel = (s) => ({ unfinished: '待提交', to_review: '待批阅', done: '完成' }[String(s || '')] || '待提交');

        const showList = () => {
            listPanel.classList.remove('hidden');
            detailPanel.classList.add('hidden');
            workbenchPanel.classList.add('hidden');
            detailState0.assessmentId = '';
            wb = { mode: 'mark', taskId: null, candidate: null, overview: null, paper: null, responses: {}, marks: {}, activeQuestionId: '' };
        };
        const showDetail = (assessmentId) => {
            listPanel.classList.add('hidden');
            detailPanel.classList.remove('hidden');
            workbenchPanel.classList.add('hidden');
            detailState0.assessmentId = String(assessmentId || '');
        };
        const showWorkbench = (mode, candidate) => {
            listPanel.classList.add('hidden');
            detailPanel.classList.add('hidden');
            workbenchPanel.classList.remove('hidden');
            wb.mode = mode === 'view' ? 'view' : 'mark';
            wb.candidate = candidate || null;
            wb.taskId = candidate?.taskId ?? null;
        };

        const setPager = (pagerEl, state, onChange) => {
            const totalPages = Math.max(1, Math.ceil((Number(state.total || 0) || 0) / (Number(state.pageSize || 20) || 20)));
            const page = Math.max(1, Math.min(totalPages, Number(state.page || 1) || 1));
            const prevDisabled = page <= 1;
            const nextDisabled = page >= totalPages;
            pagerEl.innerHTML = `
                <span style="color:rgba(17,17,17,.55);">第 ${page}/${totalPages} 页，共 ${Number(state.total || 0) || 0} 条</span>
                <button class="btn btn-outline btn-sm" type="button" data-pg="prev" ${prevDisabled ? 'disabled' : ''}>上一页</button>
                <button class="btn btn-outline btn-sm" type="button" data-pg="next" ${nextDisabled ? 'disabled' : ''}>下一页</button>
            `;
            pagerEl.querySelector('[data-pg="prev"]')?.addEventListener('click', () => onChange(page - 1));
            pagerEl.querySelector('[data-pg="next"]')?.addEventListener('click', () => onChange(page + 1));
        };

        const fetchList = async () => {
            const data = await apiRequest(`/api/marking-jobs?${new URLSearchParams({
                q: listState.q || '',
                status: listState.status || 'all',
                type: listState.type || 'all',
                dateStart: listState.dateStart || '',
                dateEnd: listState.dateEnd || '',
                page: String(listState.page || 1),
                pageSize: String(listState.pageSize || 20),
                sortKey: listState.sortKey || 'updatedAt',
                sortDir: listState.sortDir || 'desc'
            }).toString()}`);
            listState.total = Number(data?.total || 0) || 0;
            listState.items = Array.isArray(data?.items) ? data.items : [];
        };

        const renderList = () => {
            tableBody.innerHTML = (listState.items || []).map(it => {
                const timeText = `${String(it?.startAt || '--')} ~ ${String(it?.endAt || '--')}`;
                const pending = Number(it?.pendingCount || 0) || 0;
                const reviewed = Number(it?.reviewedCount || 0) || 0;
                const isDone = String(it?.status || '') === 'done';
                const taskBadge = `<span class="am-status-badge ${isDone ? 'st-can_publish' : 'st-marking'}">${isDone ? '已完成' : '未完成'}</span>`;
                const cls = String(it?.className || '').trim() || '--';
                const maj = String(it?.majorName || '').trim() || '--';
                return `
                    <tr data-tm-id="${String(it?.assessmentId || '')}">
                        <td>${String(it?.assessmentName || '')}</td>
                        <td>${typeLabelBackend(it?.type)}</td>
                        <td>${cls}</td>
                        <td>${maj}</td>
                        <td>${timeText}</td>
                        <td>${pending}/${reviewed}</td>
                        <td>${taskBadge}</td>
                        <td><button class="btn btn-outline btn-sm" type="button" data-tm-action="detail">查看</button></td>
                    </tr>
                `;
            }).join('') || `
                <tr><td colspan="8" style="color:rgba(17,17,17,.58);padding:16px 12px;">暂无阅卷任务。</td></tr>
            `;
            const pagerEl = ensurePager(listPanel, listPagerId);
            setPager(pagerEl, listState, async (nextPage) => {
                listState.page = nextPage;
                await fetchList().catch(e => toast(`加载失败：${e?.message || e}`, 'error'));
                renderList();
            });
        };

        const fetchOverviewAndCandidates = async () => {
            const id = String(detailState0.assessmentId || '').trim();
            if (!id) return;
            detailState0.overview = await apiRequest(`/api/marking-jobs/${encodeURIComponent(id)}`);
            const data = await apiRequest(`/api/marking-jobs/${encodeURIComponent(id)}/candidates?${new URLSearchParams({
                q: detailState0.q || '',
                status: detailState0.status || 'all',
                page: String(detailState0.page || 1),
                pageSize: String(detailState0.pageSize || 20),
                sortKey: detailState0.sortKey || 'submittedAt',
                sortDir: detailState0.sortDir || 'desc'
            }).toString()}`);
            detailState0.total = Number(data?.total || 0) || 0;
            detailState0.items = Array.isArray(data?.items) ? data.items : [];
        };

        const renderDetail = () => {
            const ov = detailState0.overview || {};
            detailTitle.textContent = '阅卷详情';
            detailMeta.textContent = `${String(ov?.assessmentName || '')} · ${typeLabelBackend(ov?.type)} · ${String(ov?.startAt || '--')} ~ ${String(ov?.endAt || '--')}`;
            detailInfo.innerHTML = `
                <div class="paper-kpi-grid" style="margin-top:0;">
                    <div class="paper-kpi-card"><div class="paper-kpi-title">需批阅/已批阅</div><div class="paper-kpi-value" style="font-size:14px;">${Number(ov?.pendingCount || 0) || 0}/${Number(ov?.reviewedCount || 0) || 0}</div></div>
                </div>
            `;

            detailBody.innerHTML = (detailState0.items || []).map(p => {
                const st = String(p?.status || '');
                const score = p?.score == null ? '--' : String(p.score);
                const submittedAt = String(p?.submittedAt || '--') || '--';
                const taskId = p?.taskId;
                const canMark = st === 'to_review' && taskId;
                const canView = st !== 'unfinished' && (p?.attemptId || taskId);
                const canRegrade = st === 'done' && taskId;
                return `
                    <tr data-tm-sid="${String(p?.userId || '')}">
                        <td>${String(p?.name || p?.userId || '')}</td>
                        <td>${String(p?.code || '--') || '--'}</td>
                        <td>${score}</td>
                        <td><span class="am-status-badge ${st === 'to_review' ? 'st-marking' : (st === 'done' ? 'st-can_publish' : 'st-not_started')}">${statusLabel(st)}</span></td>
                        <td>${submittedAt}</td>
                        <td style="text-align:right;">
                            <button class="btn btn-outline btn-sm" type="button" data-tm-s-action="view" ${canView ? '' : 'disabled'}>查看阅卷</button>
                            <button class="btn btn-primary btn-sm" type="button" data-tm-s-action="mark" ${canMark ? '' : 'disabled'}>阅卷</button>
                            <button class="btn btn-outline btn-sm" type="button" data-tm-s-action="regrade" ${canRegrade ? '' : 'disabled'}>重新批阅</button>
                        </td>
                    </tr>
                `;
            }).join('') || `
                <tr><td colspan="6" style="color:rgba(17,17,17,.58);padding:16px 12px;">暂无数据</td></tr>
            `;

            const pagerEl = ensurePager(detailPanel, detailPagerId);
            setPager(pagerEl, detailState0, async (nextPage) => {
                detailState0.page = nextPage;
                await fetchOverviewAndCandidates().catch(e => toast(`加载失败：${e?.message || e}`, 'error'));
                renderDetail();
            });
        };

        const clearScoreTimers = () => {
            Array.from(scoreSaveTimers.values()).forEach(t => { try { clearTimeout(t); } catch { } });
            scoreSaveTimers.clear();
            hasUnsavedMarkChanges = false;
        };

        const loadWorkbench = async () => {
            if (!wb.taskId) {
                toast('该考生暂无阅卷任务', 'warning');
                showDetail(detailState0.assessmentId);
                return;
            }
            const detail = await apiRequest(`/api/marking-tasks/${encodeURIComponent(String(wb.taskId))}`);
            wb.paper = detail?.markingPaper || null;
            wb.responses = {};
            const rs = detail?.responses;
            if (Array.isArray(rs)) {
                rs.forEach(r => {
                    const qid = String(r?.questionId || '');
                    if (!qid) return;
                    wb.responses[qid] = r?.value == null ? '' : String(r.value);
                });
            } else if (rs && typeof rs === 'object') {
                Object.entries(rs).forEach(([qid, v]) => {
                    if (!qid) return;
                    wb.responses[String(qid)] = v == null ? '' : String(v);
                });
            }
            wb.marks = {};
            const ms = detail?.markingScores;
            if (ms && typeof ms === 'object' && !Array.isArray(ms)) {
                Object.entries(ms).forEach(([qid, v]) => {
                    const n = Number(v);
                    if (!qid) return;
                    if (!Number.isFinite(n)) return;
                    wb.marks[String(qid)] = Math.round(n * 10) / 10;
                });
            }
            wb.activeQuestionId = '';
        };

        const isObjectiveType = (t) => ['single', 'multi', 'judge', 'blank'].includes(String(t || ''));

        const computeObjectiveScore = (q) => {
            const qid = String(q?.id || '');
            const ans = wb.responses[qid];
            if (ans == null) return 0;
            try {
                return window.ScoringEngine?.scoreObjectiveQuestion?.(q, ans) || 0;
            } catch {
                return 0;
            }
        };
        const computeTotals = () => {
            const qs = Array.isArray(wb.paper?.questions) ? wb.paper.questions : [];
            const obj = qs.filter(q => isObjectiveType(q?.type)).reduce((s, q) => s + computeObjectiveScore(q), 0);
            const sub = qs.filter(q => !isObjectiveType(q?.type)).reduce((s, q) => {
                const qid = String(q?.id || '');
                const v = wb.marks[qid];
                return s + (Number.isFinite(Number(v)) ? Number(v) : 0);
            }, 0);
            const round1 = (n) => Math.round(Number(n || 0) * 10) / 10;
            return { objective: round1(obj), subjective: round1(sub), total: round1(obj + sub) };
        };

        const renderWorkbench = () => {
            workbenchTitle.textContent = wb.mode === 'view' ? '阅卷详情' : '阅卷工作台';
            const totals = computeTotals();
            candidateTitle.textContent = `${String(wb.candidate?.name || wb.candidate?.userId || '')} · ${statusLabel(wb.candidate?.status)}`;
            candidateMeta.textContent = `学号 ${String(wb.candidate?.code || '--') || '--'} · ${String(wb.candidate?.className || '--') || '--'} · ${String(wb.candidate?.majorName || '--') || '--'} · 当前得分（暂存）${totals.total}`;

            const questions = Array.isArray(wb.paper?.questions) ? wb.paper.questions : [];
            if (!wb.activeQuestionId) {
                const firstSub = questions.find(q => !isObjectiveType(q?.type))?.id;
                wb.activeQuestionId = String(firstSub || questions[0]?.id || '');
            }

            const esc0 = (s) => String(s ?? '')
                .replace(/&/g, '&amp;')
                .replace(/</g, '&lt;')
                .replace(/>/g, '&gt;')
                .replace(/"/g, '&quot;')
                .replace(/'/g, '&#39;');
            const toPre = (s) => `<div class="tm-pre">${esc0(String(s || '--'))}</div>`;
            const typeText = (t) => ({ single: '单选题', multi: '多选题', judge: '判断题', blank: '填空题', essay: '问答题', material: '材料题' }[String(t || '')] || '题目');

            questionList.innerHTML = questions.map((q, idx) => {
                const qid = String(q?.id || '');
                const isActive = qid === String(wb.activeQuestionId || '');
                const isObj = isObjectiveType(q?.type);
                const max = Number(q?.score || 0);
                const answerText = toPre(wb.responses[qid] ?? '');
                const sysScore = isObj ? computeObjectiveScore(q) : 0;
                const marked = wb.marks[qid];
                const canScore = wb.mode !== 'view' && !isObj && String(wb.candidate?.status) === 'to_review';
                return `
                    <section class="tm-q-card ${isActive ? 'active' : ''}" id="tm-q-${qid}">
                        <div class="tm-q-top">
                            <div class="tm-q-left">
                                <span class="tm-q-no">${idx + 1}</span>
                                <span class="tm-q-title">${typeText(q?.type)}</span>
                            </div>
                            <div></div>
                        </div>
                        <div class="tm-q-fields">
                            ${q?.type === 'material' ? `<div class="tm-q-field full"><div class="k">材料内容</div><div class="v tm-pre">${esc0(String(q?.materialText || '--'))}</div></div>` : ''}
                            <div class="tm-q-field full"><div class="k">题干</div><div class="v tm-pre">${esc0(String(q?.stem || '--'))}</div></div>
                            ${Array.isArray(q?.options) && q.options.length ? `<div class="tm-q-field full"><div class="k">选项</div><div class="v tm-pre">${esc0(q.options.map(o => `${String(o.k || o.label || '')}. ${String(o.t || o.text || '')}`).join('\n'))}</div></div>` : ''}
                            <div class="tm-q-field full"><div class="k">${isObj ? '正确答案' : '参考答案'}</div><div class="v tm-pre">${esc0(window.ScoringEngine?.getQuestionAnswerDisplay?.(q) || String(q?.answer || '--'))}</div></div>
                            <div class="tm-q-field full"><div class="k">解析</div><div class="v tm-pre">${esc0(String(q?.explain || '--'))}</div></div>
                            ${q?.type === 'essay' ? `<div class="tm-q-field full"><div class="k">评判标准</div><div class="v tm-pre">${esc0(String(q?.rubric || '--'))}</div></div>` : ''}
                        </div>
                        <div class="tm-q-answer">
                            <div class="k">考生作答</div>
                            ${answerText}
                            ${isObj ? `<div style="margin-top:8px;color:rgba(17,17,17,.55);font-size:12px;">系统评分：${sysScore}/${max} 分</div>` : ''}
                            ${!isObj ? `<div style="margin-top:8px;color:rgba(17,17,17,.55);font-size:12px;" data-tm-score-text="${qid}">当前评分：${Number.isFinite(Number(marked)) ? `${marked}/${max} 分` : '--'}</div>` : ''}
                        </div>
                        ${!isObj ? `
                            <div class="tm-q-mark">
                                <div class="tm-q-mark-label">主观题得分（0-${max}）</div>
                                <input class="form-input tm-q-mark-input" type="number" min="0" max="${max}" step="0.1" data-tm-input="score" data-tm-q="${qid}" value="${Number.isFinite(Number(marked)) ? String(marked) : ''}" ${canScore ? '' : 'disabled'}>
                            </div>
                        ` : ''}
                    </section>
                `;
            }).join('');

            const legendHtml = `
                <div class="tm-answer-legend">
                    <div class="tm-legend-item"><span class="tm-legend-dot todo"></span><span>未得分</span></div>
                    <div class="tm-legend-item"><span class="tm-legend-dot partial"></span><span>部分得分</span></div>
                    <div class="tm-legend-item"><span class="tm-legend-dot done"></span><span>满分</span></div>
                    <div class="tm-legend-item"><span class="tm-legend-dot pending"></span><span>待批阅</span></div>
                </div>
            `;
            const getObjState = (q) => {
                const qid = String(q?.id || '');
                const a = wb.responses[qid];
                if (a == null || String(a).trim() === '') return 'pending';
                const got = computeObjectiveScore(q);
                const max = Number(q?.score || 0);
                if (max > 0 && got >= max) return 'done';
                return 'todo';
            };
            const getSubState = (q) => {
                const qid = String(q?.id || '');
                const max = Number(q?.score || 0);
                const v = Number(wb.marks[qid]);
                if (!Number.isFinite(v)) return 'pending';
                if (max > 0 && v >= max) return 'done';
                if (v <= 0) return 'todo';
                return 'partial';
            };
            const renderCard = (qs, kind, order) => {
                const byType = new Map();
                qs.forEach(q => {
                    const t = String(q?.type || '');
                    if (!byType.has(t)) byType.set(t, []);
                    byType.get(t).push(q);
                });
                const keys = (order || []).filter(k => (byType.get(k) || []).length);
                return keys.map(tk => {
                    const list = byType.get(tk) || [];
                    return `
                        <div class="tm-answer-section">
                            <div class="tm-answer-section-title">${typeText(tk)}</div>
                            <div class="tm-answer-grid">
                                ${list.map((q, idx) => {
                                    const qid = String(q?.id || '');
                                    const isCurrent = qid && qid === String(wb.activeQuestionId || '');
                                    const state = kind === 'obj' ? getObjState(q) : getSubState(q);
                                    const cls = ['tm-answer-item', state, isCurrent ? 'current' : ''].filter(Boolean).join(' ');
                                    return `<div class="${cls}" data-tm-q="${qid}">${idx + 1}</div>`;
                                }).join('')}
                            </div>
                        </div>
                    `;
                }).join('');
            };
            const objectiveQs = questions.filter(q => isObjectiveType(q?.type));
            const subjectiveQs = questions.filter(q => !isObjectiveType(q?.type));
            objectiveCard.innerHTML = `${legendHtml}${renderCard(objectiveQs, 'obj', ['single', 'multi', 'judge', 'blank'])}`;
            subjectiveCard.innerHTML = `${renderCard(subjectiveQs, 'sub', ['essay', 'material'])}`;

            const canFinish = wb.mode !== 'view' && String(wb.candidate?.status) === 'to_review';
            finishReviewBtn.disabled = !canFinish;
            finishNextBtn.disabled = !canFinish;
            finishReviewBtn.style.display = wb.mode === 'view' ? 'none' : '';
            finishNextBtn.style.display = wb.mode === 'view' ? 'none' : '';
            finishReviewBtn.textContent = '完成批阅';
        };

        const persistDraft = async () => {
            // 阅卷工作台评分输入的延迟保存：落后端 /draft，但不改变任务状态。
            if (wb.mode === 'view') return;
            if (String(wb.candidate?.status) !== 'to_review') return;
            if (!wb.taskId) return;
            const subjectiveQs = (wb.paper?.questions || []).filter(q => !isObjectiveType(q?.type));
            const scores = {};
            subjectiveQs.forEach(q => {
                const qid = String(q?.id || '');
                const v = Number(wb.marks[qid]);
                if (!qid) return;
                if (!Number.isFinite(v)) return;
                scores[qid] = Math.round(v * 10) / 10;
            });
            await apiRequest(`/api/marking-tasks/${encodeURIComponent(String(wb.taskId))}/draft`, {
                method: 'POST',
                body: JSON.stringify({ scores })
            });
        };

        const finishReview = async (goNext) => {
            if (wb.mode === 'view') return;
            if (String(wb.candidate?.status) !== 'to_review') return;
            if (!wb.taskId) return;
            const questions = Array.isArray(wb.paper?.questions) ? wb.paper.questions : [];
            const subjective = questions.filter(q => !isObjectiveType(q?.type));
            const missing = subjective.filter(q => !Number.isFinite(Number(wb.marks[String(q?.id || '')])));
            if (missing.length) {
                const first = String(missing[0]?.id || '');
                wb.activeQuestionId = first;
                toast(`还有 ${missing.length} 道主观题未评分`, 'warning');
                renderWorkbench();
                document.getElementById(`tm-q-${first}`)?.scrollIntoView({ behavior: 'smooth', block: 'start' });
                return;
            }
            const scores = {};
            subjective.forEach(q => {
                const qid = String(q?.id || '');
                scores[qid] = Number(wb.marks[qid]) || 0;
            });
            await apiRequest(`/api/marking-tasks/${encodeURIComponent(String(wb.taskId))}/submit`, {
                method: 'POST',
                body: JSON.stringify({ scores })
            });
            toast('已完成批阅', 'success');
            await fetchOverviewAndCandidates().catch(() => { });
            renderDetail();
            if (goNext) {
                const id = String(detailState0.assessmentId || '');
                const data = await apiRequest(`/api/marking-jobs/${encodeURIComponent(id)}/candidates?${new URLSearchParams({
                    status: 'to_review',
                    page: '1',
                    pageSize: '200',
                    sortKey: detailState0.sortKey || 'submittedAt',
                    sortDir: detailState0.sortDir || 'desc'
                }).toString()}`);
                const pend = Array.isArray(data?.items) ? data.items : [];
                if (!pend.length) {
                    showDetail(id);
                    return;
                }
                const curUid = String(wb.candidate?.userId || '');
                const idx = pend.findIndex(x => String(x?.userId || '') === curUid);
                const next = pend[(idx >= 0 ? idx + 1 : 0) % pend.length];
                showWorkbench('mark', next);
                await loadWorkbench().catch(e => toast(`加载阅卷失败：${e?.message || e}`, 'error'));
                renderWorkbench();
                return;
            }
            showDetail(detailState0.assessmentId);
        };

        const openBackConfirmBackend = () => {
            if (backConfirmBody) {
                backConfirmBody.textContent = hasUnsavedMarkChanges
                    ? '当前存在未保存的评分修改，是否保存后返回学生列表？'
                    : '是否保存后返回学生列表？';
            }
            backConfirmModal.classList.remove('hidden');
        };
        const closeBackConfirmBackend = () => {
            backConfirmModal.classList.add('hidden');
        };
        backConfirmClose.addEventListener('click', closeBackConfirmBackend);
        backConfirmCancel.addEventListener('click', closeBackConfirmBackend);
        backConfirmModal.addEventListener('click', (e) => { if (e.target === backConfirmModal) closeBackConfirmBackend(); });

        workbenchBack.addEventListener('click', () => {
            if (wb.mode === 'view') {
                showDetail(detailState0.assessmentId);
                renderDetail();
                return;
            }
            openBackConfirmBackend();
        });
        backConfirmDiscard.addEventListener('click', () => {
            closeBackConfirmBackend();
            clearScoreTimers();
            showDetail(detailState0.assessmentId);
            renderDetail();
        });
        backConfirmSave.addEventListener('click', async () => {
            closeBackConfirmBackend();
            try {
                await persistDraft();
                hasUnsavedMarkChanges = false;
                showDetail(detailState0.assessmentId);
                await fetchOverviewAndCandidates().catch(() => { });
                renderDetail();
            } catch (e) {
                toast(`保存失败：${e?.message || e}`, 'error');
                hasUnsavedMarkChanges = true;
            }
        });

        view.addEventListener('click', async (e) => {
            const detailBtn = e.target.closest?.('[data-tm-action="detail"]');
            if (detailBtn) {
                const row = detailBtn.closest('tr[data-tm-id]');
                const id = row?.getAttribute('data-tm-id') || '';
                if (!id) return;
                showDetail(id);
                detailSearchInput.value = '';
                detailFilterStatus.value = 'all';
                detailState0.q = '';
                detailState0.status = 'all';
                detailState0.page = 1;
                await fetchOverviewAndCandidates().catch(err => toast(`加载失败：${err?.message || err}`, 'error'));
                renderDetail();
                return;
            }

            const sortTh = e.target?.closest?.('.am-sortable[data-tm-sort]');
            if (sortTh && !detailPanel.classList.contains('hidden')) {
                const key = String(sortTh.getAttribute('data-tm-sort') || '');
                if (!key) return;
                if (detailState0.sortKey === key) detailState0.sortDir = detailState0.sortDir === 'asc' ? 'desc' : 'asc';
                else { detailState0.sortKey = key; detailState0.sortDir = key === 'submittedAt' ? 'desc' : 'asc'; }
                await fetchOverviewAndCandidates().catch(() => { });
                renderDetail();
                return;
            }

            const qBtn = e.target.closest?.('.tm-answer-item[data-tm-q]');
            if (qBtn && !workbenchPanel.classList.contains('hidden')) {
                const qid = String(qBtn.getAttribute('data-tm-q') || '');
                if (!qid) return;
                wb.activeQuestionId = qid;
                renderWorkbench();
                document.getElementById(`tm-q-${qid}`)?.scrollIntoView({ behavior: 'smooth', block: 'start' });
                return;
            }

            const sAction = e.target.closest?.('[data-tm-s-action]');
            if (sAction && !detailPanel.classList.contains('hidden')) {
                const a = String(sAction.getAttribute('data-tm-s-action') || '');
                const sid = String(sAction.closest('tr')?.getAttribute('data-tm-sid') || '');
                const cand = (detailState0.items || []).find(x => String(x?.userId || '') === sid) || null;
                if (!cand) return;
                if (a === 'view') {
                    showWorkbench('view', cand);
                    await loadWorkbench().catch(err => toast(`加载阅卷失败：${err?.message || err}`, 'error'));
                    renderWorkbench();
                }
                if (a === 'mark') {
                    showWorkbench('mark', cand);
                    if (cand.taskId) {
                        try {
                            await apiRequest(`/api/marking-tasks/${encodeURIComponent(String(cand.taskId))}/claim`, { method: 'POST' });
                        } catch (err) {
                            toast(`领取任务失败：${err?.message || err}`, 'error');
                            showDetail(detailState0.assessmentId);
                            renderDetail();
                            return;
                        }
                    }
                    await loadWorkbench().catch(err => toast(`加载阅卷失败：${err?.message || err}`, 'error'));
                    renderWorkbench();
                }
                if (a === 'regrade') {
                    if (!cand.taskId) return;
                    try {
                        await apiRequest(`/api/marking-tasks/${encodeURIComponent(String(cand.taskId))}/reset`, { method: 'POST' });
                        toast('已重置为待批阅', 'success');
                    } catch (err) {
                        toast(`重新批阅失败：${err?.message || err}`, 'error');
                        return;
                    }
                    await fetchOverviewAndCandidates().catch(() => { });
                    renderDetail();
                }
                return;
            }
        });

        view.addEventListener('input', (e) => {
            const t = e.target;
            if (!(t instanceof HTMLInputElement)) return;
            if (t.getAttribute('data-tm-input') !== 'score') return;
            if (wb.mode === 'view') return;
            if (String(wb.candidate?.status) !== 'to_review') return;
            const qid = String(t.getAttribute('data-tm-q') || '');
            const q = (wb.paper?.questions || []).find(x => String(x?.id || '') === qid) || null;
            if (!q || isObjectiveType(q?.type)) return;
            const max = Number(q?.score || 0);
            const raw = String(t.value ?? '').trim();
            if (!raw) {
                delete wb.marks[qid];
                hasUnsavedMarkChanges = true;
                return;
            }
            const score = Number(raw);
            if (!Number.isFinite(score) || score < 0 || score > max) return;
            wb.marks[qid] = Math.round(score * 10) / 10;
            hasUnsavedMarkChanges = true;
            const scoreText = document.querySelector(`[data-tm-score-text="${qid}"]`);
            if (scoreText) scoreText.textContent = `当前评分：${wb.marks[qid]}/${max} 分`;

            scoreSaveTimers.get(qid) && clearTimeout(scoreSaveTimers.get(qid));
            scoreSaveTimers.set(qid, setTimeout(() => {
                persistDraft().catch(err => toast(`评分保存失败：${err?.message || err}`, 'warning'));
                scoreSaveTimers.delete(qid);
                hasUnsavedMarkChanges = scoreSaveTimers.size > 0;
                renderWorkbench();
            }, 450));
        });

        view.addEventListener('change', (e) => {
            const t = e.target;
            if (!(t instanceof HTMLInputElement)) return;
            if (t.getAttribute('data-tm-input') !== 'score') return;
            const qid = String(t.getAttribute('data-tm-q') || '');
            const q = (wb.paper?.questions || []).find(x => String(x?.id || '') === qid) || null;
            if (!q) return;
            const max = Number(q?.score || 0);
            const raw = String(t.value ?? '').trim();
            if (!raw) return;
            const score = Number(raw);
            if (!Number.isFinite(score) || score < 0 || score > max) toast(`请输入 0-${max} 的得分`, 'warning');
        });

        finishReviewBtn.addEventListener('click', () => { finishReview(false).catch(e => toast(`提交失败：${e?.message || e}`, 'error')); });
        finishNextBtn.addEventListener('click', () => { finishReview(true).catch(e => toast(`提交失败：${e?.message || e}`, 'error')); });

        filterStatus.addEventListener('change', async () => {
            listState.status = String(filterStatus.value || 'all');
            listState.page = 1;
            await fetchList().catch(e => toast(`加载失败：${e?.message || e}`, 'error'));
            renderList();
        });
        filterType.addEventListener('change', async () => {
            listState.type = String(filterType.value || 'all');
            listState.page = 1;
            await fetchList().catch(e => toast(`加载失败：${e?.message || e}`, 'error'));
            renderList();
        });
        filterDateStart.addEventListener('change', async () => {
            listState.dateStart = String(filterDateStart.value || '');
            listState.page = 1;
            await fetchList().catch(e => toast(`加载失败：${e?.message || e}`, 'error'));
            renderList();
        });
        filterDateEnd.addEventListener('change', async () => {
            listState.dateEnd = String(filterDateEnd.value || '');
            listState.page = 1;
            await fetchList().catch(e => toast(`加载失败：${e?.message || e}`, 'error'));
            renderList();
        });
        searchBtn.addEventListener('click', async () => {
            listState.q = String(searchInput.value || '').trim();
            listState.page = 1;
            await fetchList().catch(e => toast(`加载失败：${e?.message || e}`, 'error'));
            renderList();
        });
        searchInput.addEventListener('keydown', async (e) => {
            if (e.key !== 'Enter') return;
            listState.q = String(searchInput.value || '').trim();
            listState.page = 1;
            await fetchList().catch(err => toast(`加载失败：${err?.message || err}`, 'error'));
            renderList();
        });
        resetBtn.addEventListener('click', async () => {
            filterStatus.value = 'all';
            filterType.value = 'all';
            filterDateStart.value = '';
            filterDateEnd.value = '';
            searchInput.value = '';
            listState.q = '';
            listState.status = 'all';
            listState.type = 'all';
            listState.dateStart = '';
            listState.dateEnd = '';
            listState.page = 1;
            await fetchList().catch(e => toast(`加载失败：${e?.message || e}`, 'error'));
            renderList();
        });

        const applyDetailFilters = async () => {
            detailState0.q = String(detailSearchInput.value || '').trim();
            detailState0.status = String(detailFilterStatus.value || 'all');
            detailState0.page = 1;
            await fetchOverviewAndCandidates().catch(e => toast(`加载失败：${e?.message || e}`, 'error'));
            renderDetail();
        };
        detailSearchBtn.addEventListener('click', () => applyDetailFilters());
        detailSearchInput.addEventListener('keydown', (e) => { if (e.key === 'Enter') applyDetailFilters(); });
        detailFilterStatus.addEventListener('change', () => applyDetailFilters());
        detailResetBtn.addEventListener('click', async () => {
            detailSearchInput.value = '';
            detailFilterStatus.value = 'all';
            detailState0.q = '';
            detailState0.status = 'all';
            detailState0.page = 1;
            await fetchOverviewAndCandidates().catch(e => toast(`加载失败：${e?.message || e}`, 'error'));
            renderDetail();
        });
        detailBack.addEventListener('click', async () => {
            showList();
            await fetchList().catch(() => { });
            renderList();
        });

        showList();
        fetchList()
            .then(() => renderList())
            .catch((e) => {
                toast(`阅卷模块加载失败：${e?.message || e}`, 'error');
            });
        return;
    }

    const loadAssessmentStore = () => {
        try {
            const raw = sessionStorage.getItem('amDemoAssessments');
            if (!raw) return [];
            const parsed = JSON.parse(raw);
            return Array.isArray(parsed) ? parsed : [];
        } catch {
            return [];
        }
    };
    const saveAssessmentStore = (items) => {
        try { sessionStorage.setItem('amDemoAssessments', JSON.stringify(items || [])); } catch { }
        window.dispatchEvent(new Event('amStoreUpdated'));
    };

    const loadHomeworkItems = () => {
        try {
            const raw = sessionStorage.getItem('homeworkLibraryItems:v1');
            if (!raw) return [];
            const parsed = JSON.parse(raw);
            return Array.isArray(parsed) ? parsed : [];
        } catch {
            return [];
        }
    };

    const loadPaperMap = () => {
        try {
            const raw = sessionStorage.getItem('paperLibraryPaperMap');
            if (!raw) return {};
            const parsed = JSON.parse(raw);
            return parsed && typeof parsed === 'object' ? parsed : {};
        } catch {
            return {};
        }
    };

    const STORAGE_HW_TM = 'hwTeacherMarkingTasks:v1';
    const loadHomeworkTaskStore = () => {
        try {
            const raw = sessionStorage.getItem(STORAGE_HW_TM);
            if (!raw) return [];
            const parsed = JSON.parse(raw);
            return Array.isArray(parsed) ? parsed : [];
        } catch {
            return [];
        }
    };
    const saveHomeworkTaskStore = (items) => {
        try { sessionStorage.setItem(STORAGE_HW_TM, JSON.stringify(items || [])); } catch { }
        window.dispatchEvent(new Event('amStoreUpdated'));
    };

    const typeLabel = (t) => {
        const map = { job: '岗位技能测评', regular: '常规测评', personality: '性格测评', homework: '作业' };
        return map[String(t || '')] || '岗位技能测评';
    };
    const runStatusLabel = (s) => {
        const map = {
            draft: '草稿',
            not_started: '未开始',
            in_progress: '进行中',
            ended: '已结束',
            marking: '批阅中'
        };
        return map[String(s || '')] || '未开始';
    };
    const scoreStatusLabel = (s) => {
        const map = { unpublished: '未发布', published: '已发布' };
        return map[String(s || '')] || '未发布';
    };

    const canPublishScore = (it) => {
        if (!it) return false;
        if (String(it.scoreStatus || 'unpublished') === 'published') return false;
        const rs = String(it.runStatus || it.status || '');
        if (rs !== 'ended') return false;
        if (it.needMarking === true && it.markingCompleted !== true) return false;
        return true;
    };

    const syncLegacyStatus = (it) => {
        if (!it) return it;
        const scoreStatus = String(it.scoreStatus || 'unpublished');
        if (scoreStatus === 'published') {
            it.status = 'score_published';
            return it;
        }
        if (canPublishScore(it)) {
            it.status = 'can_publish';
            return it;
        }
        const rs = String(it.runStatus || it.status || 'not_started');
        it.status = rs;
        return it;
    };

    const normalizeAssessmentItem = (it) => {
        if (!it || typeof it !== 'object') return it;
        const legacy = String(it.status || '');
        let runStatus = String(it.runStatus || '');
        let scoreStatus = String(it.scoreStatus || '');

        if (!runStatus) {
            if (legacy === 'can_publish') runStatus = 'ended';
            else if (legacy === 'score_published') runStatus = 'ended';
            else if (['draft', 'not_started', 'in_progress', 'ended', 'marking'].includes(legacy)) runStatus = legacy;
            else runStatus = 'not_started';
        }

        if (!scoreStatus) {
            if (legacy === 'score_published') scoreStatus = 'published';
            else scoreStatus = 'unpublished';
        }

        if (runStatus === 'marking' && it.markingCompleted === true) runStatus = 'ended';
        if (runStatus === 'ended' && it.needMarking === true && it.markingCompleted !== true) runStatus = 'marking';

        it.runStatus = runStatus;
        it.scoreStatus = scoreStatus;
        return syncLegacyStatus(it);
    };

    const typeLabels = {
        single: '单选题',
        multi: '多选题',
        judge: '判断题',
        blank: '填空题',
        essay: '问答题',
        material: '材料题'
    };
    const getQuestionTypeLabel = (t) => typeLabels[String(t || '')] || '题目';
    const isObjectiveType = (t) => ['single', 'multi', 'judge', 'blank'].includes(String(t || ''));

    const hashNum = (s) => {
        const str = String(s || '');
        let h = 0;
        for (let i = 0; i < str.length; i += 1) h = (h * 31 + str.charCodeAt(i)) >>> 0;
        return h || 1;
    };

    const ensurePaper = (it) => {
        const normalizePaper = (paper) => {
            if (!paper || !Array.isArray(paper.questions)) return paper;
            const normalizeOne = (q) => {
                try {
                    window.ScoringEngine?.normalizeQuestionSchemaInPlace?.(q);
                } catch {
                }
                if (q && q.type === 'material') {
                    (Array.isArray(q.subQuestions) ? q.subQuestions : []).forEach(sq => normalizeOne(sq));
                }
            };
            paper.questions.forEach((q) => {
                const type = String(q?.type || '');
                if (type === 'essay') {
                    if (!q.rubric) {
                        q.rubric = [
                            '结构与条理：是否有清晰步骤/分点表达',
                            '关键点覆盖：是否覆盖目标、约束、步骤、验证、风险',
                            '可执行性：方案是否可落地，是否给出可验证的方法',
                            '表达质量：表述是否准确，逻辑是否自洽'
                        ].join('\n');
                    }
                }
                normalizeOne(q);
            });
            return paper;
        };

        if (it && it.tmPaper && Array.isArray(it.tmPaper.questions) && it.tmPaper.questions.length) {
            return normalizePaper(it.tmPaper);
        }
        const seed = hashNum(`${it?.id || ''}|${it?.type || ''}|${it?.content?.testId || ''}`);
        const pick = (arr, i) => arr[i % arr.length];
        const topics = [
            '网络安全基础', '数据分析基础', 'Web 前端', '数据库设计', 'Python 基础', 'Linux 运维', '职业素养'
        ];
        const t = pick(topics, seed % topics.length);
        const diff = ['简单', '中等', '困难'];
        const difficulties = pick(diff, (seed >>> 2) % diff.length);
        const abilitiesPool = ['问题分析', '方案设计', '安全意识', '沟通表达', '代码规范', '数据处理'];
        const pickAbilities = (n, s) => {
            const res = [];
            for (let i = 0; i < n; i += 1) {
                res.push(pick(abilitiesPool, (s + i * 3) % abilitiesPool.length));
            }
            return Array.from(new Set(res));
        };
        const options = [
            { k: 'A', t: `强化输入校验与边界检查（${t}）` },
            { k: 'B', t: `忽略异常并继续执行以提升吞吐（${t}）` },
            { k: 'C', t: `建立监控告警与指标看板（${t}）` },
            { k: 'D', t: `仅在出现事故后再补齐流程（${t}）` }
        ];
        const questions = [
            {
                id: 'q1',
                type: 'single',
                score: 5,
                difficulty: difficulties,
                abilities: pickAbilities(2, seed),
                source: '系统',
                stem: `关于「${t}」的描述，以下哪项是正确的？`,
                options,
                answer: 'A',
                explain: '选择符合规范与最佳实践的选项。'
            },
            {
                id: 'q2',
                type: 'judge',
                score: 5,
                difficulty: difficulties,
                abilities: pickAbilities(1, seed >>> 3),
                source: '系统',
                stem: `【判断】在实际项目中，所有输入都可以默认可信。`,
                answer: '错误',
                explain: '所有外部输入都应被视为不可信，需校验与防护。'
            },
            {
                id: 'q3',
                type: 'multi',
                score: 10,
                difficulty: difficulties,
                abilities: pickAbilities(2, seed >>> 4),
                source: '系统',
                stem: `【多选】下列哪些做法有助于提升「${t}」的质量？`,
                options,
                answer: 'A,C',
                explain: '选择能提升质量与可观测性的做法。'
            },
            {
                id: 'q4',
                type: 'blank',
                score: 10,
                difficulty: difficulties,
                abilities: pickAbilities(1, seed >>> 5),
                source: '系统',
                stem: `【填空】请写出一个你熟悉的「${t}」相关关键指标/概念（1 个即可）。`,
                answer: '可用性',
                explain: '示例：可用性/延迟/吞吐/错误率/覆盖率等。'
            },
            {
                id: 'q5',
                type: 'essay',
                score: 20,
                difficulty: difficulties,
                abilities: pickAbilities(3, seed >>> 6),
                source: '系统',
                stem: `【问答】请结合场景说明你会如何完成「${t}」相关任务，并给出关键步骤。`,
                answer: '参考要点：明确目标与约束、拆解步骤、关键指标、风险与验证方案。',
                explain: '评分关注：结构化表达、关键步骤完整性、验证可行性。',
                allowAttachmentUpload: true
            },
            {
                id: 'q6',
                type: 'essay',
                score: 20,
                difficulty: difficulties,
                abilities: pickAbilities(2, seed >>> 7),
                source: '系统',
                stem: `【问答】请说明你的方案如何验证正确性，并如何做复盘改进。`,
                answer: '参考要点：验证维度、用例设计、监控与回归、复盘记录与改进闭环。',
                explain: '评分关注：验证覆盖、复盘闭环、可执行性。'
            },
            {
                id: 'q7',
                type: 'material',
                score: 30,
                difficulty: difficulties,
                abilities: pickAbilities(3, seed >>> 8),
                source: '系统',
                materialText: `材料：某系统在高峰期出现响应变慢与错误率上升。请结合监控数据与日志分析思路，给出定位步骤与改进方案。`,
                stem: `【材料题】给定一段业务材料，请提取关键信息并输出分析结论与理由（不少于 80 字）。`,
                answer: '参考要点：关键现象、可能原因假设、验证路径、改进措施与风险控制。',
                explain: '评分关注：信息提取、逻辑链条、方案合理性。'
            }
        ];
        const paper = { id: `tm-paper-${String(it?.id || '')}`, name: String(it?.name || '测评'), questions };
        const normalized = normalizePaper(paper);
        if (it) it.tmPaper = normalized;
        return normalized;
    };

    const ensurePersonMeta = (p) => {
        if (!p) return;
        const v = String(p.className || '');
        if (p.majorName == null) {
            if (v.includes('计应')) p.majorName = '软件工程';
            else if (v.includes('大数据')) p.majorName = '大数据技术';
            else p.majorName = '电子商务';
        }
        if (p.code == null) {
            const raw = String(p.id || '').replace(/\D/g, '') || String(Math.floor(Math.random() * 9000 + 1000));
            p.code = `2026${raw.padStart(4, '0')}`;
        }
    };

    const ensurePersonAnswers = (it, p) => {
        if (!it || !p) return;
        const paper = ensurePaper(it);
        if (!p.tmAnswers || typeof p.tmAnswers !== 'object') p.tmAnswers = {};
        if (!p.tmMarks || typeof p.tmMarks !== 'object') p.tmMarks = {};

        paper.questions.forEach((q, idx) => {
            const qid = String(q.id || '');
            if (!qid) return;
            if (!p.tmAnswers[qid]) {
                const seed = hashNum(`${p.id}|${it.id}|${qid}`);
                if (isObjectiveType(q.type)) {
                    const keys = Array.isArray(q.options) ? q.options.map(o => String(o.k || o.label || '')).filter(Boolean) : ['A', 'B', 'C', 'D'];
                    const pickKey = (i) => keys[i % keys.length] || keys[0] || 'A';
                    if (String(q.type) === 'multi') {
                        const a = pickKey(seed);
                        const b = pickKey(seed >>> 3);
                        const value = Array.from(new Set([a, b])).sort().join(',');
                        p.tmAnswers[qid] = { value };
                    } else if (String(q.type) === 'judge') {
                        p.tmAnswers[qid] = { value: (seed % 2 === 0) ? '正确' : '错误' };
                    } else if (String(q.type) === 'blank') {
                        const pool = ['可用性', '延迟', '吞吐', '错误率', '覆盖率'];
                        p.tmAnswers[qid] = { value: pool[seed % pool.length] || '可用性' };
                    } else {
                        p.tmAnswers[qid] = { value: pickKey(seed) };
                    }
                } else {
                    const txt = [
                        '我会先明确目标与约束，然后拆解步骤并制定验证方案。',
                        '重点关注关键指标与异常情况，结合示例进行说明。',
                        '最后给出复盘要点与可改进项，形成闭环。'
                    ].join('');
                    p.tmAnswers[qid] = { value: `第 ${idx + 1} 题作答：${txt}` };
                    if (String(q.type) === 'essay' && q.allowAttachmentUpload === true && window.AttachmentUtils) {
                        const attemptKey = `tmAttempt:${String(it.id || '')}`;
                        const existing = window.AttachmentUtils.getAttachments({ attemptKey, questionId: qid });
                        if (!existing.length) {
                            try {
                                const file = new File([new Blob(['demo'], { type: 'application/pdf' })], '示例附件.pdf', { type: 'application/pdf' });
                                window.AttachmentUtils.addFiles({ attemptKey, questionId: qid, files: [file] });
                            } catch {
                            }
                        }
                        p.tmAnswers[qid].attachments = window.AttachmentUtils.getAttachments({ attemptKey, questionId: qid });
                    }
                }
            }
        });
    };

    const syncBackendMarkingTasksIntoAssessments = async () => {
        try {
            const tasks = await apiRequest('/api/marking-tasks');
            if (!Array.isArray(tasks) || tasks.length === 0) return;
            const assessments = await apiRequest('/api/assessments');
            if (!Array.isArray(assessments) || assessments.length === 0) return;

            const byAssessmentId = new Map(assessments.map(a => [String(a?.id || ''), a]));
            const needDetail = tasks.slice(0, 50);
            for (const t of needDetail) {
                const assessmentId = String(t?.assessmentId || '');
                const taskId = t?.taskId;
                if (!assessmentId || !taskId) continue;
                const a = byAssessmentId.get(assessmentId);
                if (!a) continue;

                let detail = null;
                try {
                    detail = await apiRequest(`/api/marking-tasks/${encodeURIComponent(String(taskId))}`);
                } catch {
                    detail = null;
                }

                if (!Array.isArray(a.people)) a.people = [];
                const studentId = String(t?.studentId || detail?.userId || '');
                if (!studentId) continue;
                let p = a.people.find(x => String(x?.id || '') === studentId) || null;
                if (!p) {
                    p = { id: studentId, name: String(t?.studentName || studentId), className: String(t?.className || ''), status: 'to_mark' };
                    a.people.push(p);
                }

                p.status = 'to_mark';
                p.submittedAt = String(t?.submittedAt || '');
                p.tmTaskId = taskId;
                p.tmAttemptId = t?.attemptId;
                if (String(t?.status || '') === 'done') {
                    p.reviewed = true;
                    p.marked = true;
                    if (t.totalScore != null) p.score = t.totalScore;
                } else {
                    p.reviewed = false;
                    p.marked = false;
                }

                const paper = ensurePaper(a);
                if (!p.tmAnswers || typeof p.tmAnswers !== 'object') p.tmAnswers = {};
                if (detail && detail.responses) {
                    const map = {};
                    const rs = detail.responses;
                    if (Array.isArray(rs)) {
                        rs.forEach(r => {
                            const qid = String(r?.questionId || '');
                            if (!qid) return;
                            map[qid] = { value: r?.value == null ? '' : String(r.value) };
                        });
                    }
                    paper.questions.forEach(q => {
                        const qid = String(q?.id || '');
                        if (!qid) return;
                        if (map[qid]) p.tmAnswers[qid] = map[qid];
                        else if (!p.tmAnswers[qid]) p.tmAnswers[qid] = { value: '' };
                    });
                }
                if (detail && detail.markingScores && typeof detail.markingScores === 'object' && !Array.isArray(detail.markingScores)) {
                    if (!p.tmMarks || typeof p.tmMarks !== 'object') p.tmMarks = {};
                    Object.entries(detail.markingScores).forEach(([qid, score]) => {
                        const v = Number(score);
                        if (!qid) return;
                        if (!Number.isFinite(v)) return;
                        p.tmMarks[String(qid)] = { score: Math.round(v * 10) / 10 };
                    });
                }
                a.needMarking = true;
                a.markingCompleted = String(t?.status || '') === 'done';
                a.runStatus = a.markingCompleted ? 'ended' : 'marking';
                a.status = a.runStatus;
            }

            const next = Array.from(byAssessmentId.values()).map(normalizeAssessmentItem);
            try {
                sessionStorage.setItem('amDemoAssessments', JSON.stringify(next));
                window.dispatchEvent(new Event('amStoreUpdated'));
            } catch {
            }
        } catch {
        }
    };

    const getPeopleUiStatus = (it, p) => {
        const needMarking = it?.needMarking === true;
        const s = String(p?.status || '');
        const reviewed = p?.reviewed === true || p?.marked === true || it?.markingCompleted === true;
        if (needMarking) {
            if (s === 'submitted' || s === 'to_mark') return reviewed ? 'done' : 'to_review';
            return 'unfinished';
        }
        if (s === 'submitted' || s === 'to_mark') return 'done';
        return 'unfinished';
    };
    const peopleStatusLabel = (uiStatus) => {
        const map = { unfinished: '未完成', to_review: '待批阅', done: '已完成' };
        return map[String(uiStatus || '')] || '未完成';
    };

    const demoTeachers = [
        { id: 'tch-001', name: '刘老师' },
        { id: 'tch-002', name: '周老师' },
        { id: 'tch-003', name: '吴老师' }
    ];

    const pad2 = (n) => String(n).padStart(2, '0');
    const fmtYmd = (d) => {
        const x = d instanceof Date ? d : new Date(d);
        if (Number.isNaN(x.getTime())) return '--';
        return `${x.getFullYear()}-${pad2(x.getMonth() + 1)}-${pad2(x.getDate())}`;
    };
    const fmtNow = () => {
        const d = new Date();
        return `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())} ${pad2(d.getHours())}:${pad2(d.getMinutes())}`;
    };

    const ensureSeedTasks = () => {
        try {
            const seeded = sessionStorage.getItem('tmSeeded:v1') === '1';
            if (seeded) return;
        } catch {
        }

        const items = loadAssessmentStore();
        const existing = new Set(items.map(it => String(it?.id || '')));
        const mkId = (base) => {
            let n = Number(base) || 1;
            let id = `am-tm-${String(n).padStart(3, '0')}`;
            while (existing.has(id)) {
                n += 1;
                id = `am-tm-${String(n).padStart(3, '0')}`;
            }
            existing.add(id);
            return id;
        };

        const demoPeople = [
            { id: 'stu-101', name: '陈一', className: '计应2303' },
            { id: 'stu-102', name: '周二', className: '计应2303' },
            { id: 'stu-103', name: '吴三', className: '计应2304' },
            { id: 'stu-104', name: '郑四', className: '计应2304' },
            { id: 'stu-105', name: '王五', className: '大数据2302' },
            { id: 'stu-106', name: '赵六', className: '大数据2302' },
            { id: 'stu-107', name: '钱七', className: '电商2301' },
            { id: 'stu-108', name: '孙八', className: '电商2301' }
        ];

        const buildPeople = (offset) => {
            const list = demoPeople.slice(offset).concat(demoPeople.slice(0, offset)).slice(0, 6);
            const st = ['submitted', 'to_mark', 'submitted', 'in_progress', 'not_started', 'not_started'];
            return list.map((p, idx) => ({ ...p, status: st[idx] || 'not_started' }));
        };

        const baseNow = Date.now();
        const candidates = [
            { name: '岗位技能测评-网络安全（待批阅）', type: 'job', teacher: 'tch-001', offset: 0, dayShift: -1 },
            { name: '常规测评-Python 基础（待批阅）', type: 'regular', teacher: 'tch-002', offset: 2, dayShift: -3 },
            { name: '岗位技能测评-数据分析（待批阅）', type: 'job', teacher: 'tch-003', offset: 4, dayShift: -2 },
            { name: '常规测评-数据库（待批阅）', type: 'regular', teacher: 'tch-001', offset: 1, dayShift: -4 }
        ];

        const newItems = candidates.map((c, idx) => {
            const start = new Date(baseNow + (c.dayShift - 1) * 86400000);
            const end = new Date(baseNow + (c.dayShift + 2) * 86400000);
            const cleanName = String(c.name || '').replace(/（.*?）/g, '').trim();
            return {
                id: mkId(10 + idx),
                name: cleanName || c.name,
                type: c.type,
                required: idx % 2 === 0,
                runStatus: 'in_progress',
                scoreStatus: 'unpublished',
                status: 'in_progress',
                startAt: `${fmtYmd(start)} 08:00`,
                endAt: `${fmtYmd(end)} 23:59`,
                maxAttempts: 1,
                attemptStrategy: 'last',
                content: { testType: c.type, testId: `tm-demo-${idx + 1}`, testName: c.name },
                needMarking: true,
                markingCompleted: false,
                graders: [c.teacher],
                createdAt: fmtNow(),
                people: buildPeople(c.offset).map(p => {
                    const s = String(p?.status || '');
                    if (s === 'submitted' || s === 'to_mark') {
                        return { ...p, submittedAt: `${fmtYmd(end)} 18:20` };
                    }
                    return p;
                })
            };
        });

        items.unshift(...newItems.map(normalizeAssessmentItem));
        saveAssessmentStore(items);
        try { sessionStorage.setItem('tmSeeded:v1', '1'); } catch { }
    };

    ensureSeedTasks();

    let activeAssessmentId = '';
    let activeStudentId = '';
    let activeQuestionId = '';
    let workbenchMode = 'mark';
    const scoreSaveTimers = new Map();
    const pendingMarkScores = new Map();
    let hasUnsavedMarkChanges = false;
    const detailState = {
        q: '',
        status: 'all',
        sortKey: 'submittedAt',
        sortDir: 'desc'
    };

    const computeCounts = (it) => {
        const people = Array.isArray(it?.people) ? it.people : [];
        const submitted = people.filter(p => {
            const s = String(p?.status || '');
            return s === 'submitted' || s === 'to_mark';
        });
        const pending = submitted.filter(p => getPeopleUiStatus(it, p) === 'to_review');
        return { submittedCount: submitted.length, pendingCount: pending.length };
    };

    const showList = () => {
        listPanel.classList.remove('hidden');
        detailPanel.classList.add('hidden');
        workbenchPanel.classList.add('hidden');
        activeAssessmentId = '';
        activeStudentId = '';
        activeQuestionId = '';
        workbenchMode = 'mark';
        renderList();
    };

    const showDetail = (id) => {
        listPanel.classList.add('hidden');
        detailPanel.classList.remove('hidden');
        workbenchPanel.classList.add('hidden');
        activeAssessmentId = String(id || '');
        activeStudentId = '';
        activeQuestionId = '';
        workbenchMode = 'mark';
        detailSearchInput.value = String(detailState.q || '');
        detailFilterStatus.value = String(detailState.status || 'all');
        renderDetail();
    };

    const showWorkbench = (id, mode, studentId) => {
        listPanel.classList.add('hidden');
        detailPanel.classList.add('hidden');
        workbenchPanel.classList.remove('hidden');
        activeAssessmentId = String(id || '');
        activeStudentId = String(studentId || '');
        activeQuestionId = '';
        workbenchMode = mode === 'view' ? 'view' : 'mark';
        renderWorkbench();
    };

    window.addEventListener('amStoreUpdated', () => {
        if (!workbenchPanel || !listPanel || !detailPanel) return;
        if (!workbenchPanel.classList.contains('hidden')) {
            renderWorkbench();
            return;
        }
        if (!detailPanel.classList.contains('hidden')) {
            renderDetail();
            return;
        }
        if (!listPanel.classList.contains('hidden')) {
            renderList();
        }
    });

    const renderList = () => {
        const displayNameOf = (name) => {
            const s = String(name || '');
            return s.replace(/(\s*[（(][^）)]*[）)])+\s*$/g, '').trim() || s.trim();
        };

        const formatSummaryList = (items, max = 2) => {
            const list = Array.from(new Set((items || []).map(x => String(x || '').trim()).filter(Boolean))).sort();
            if (!list.length) return '--';
            if (list.length <= max) return list.join('、');
            return `${list.slice(0, max).join('、')}等`;
        };

        const parseTs = (s) => {
            const v = String(s || '').trim();
            if (!v) return NaN;
            const iso = v.includes('T') ? v : v.replace(' ', 'T');
            const d = new Date(iso);
            const ts = d.getTime();
            return Number.isFinite(ts) ? ts : NaN;
        };

        const q = String(searchInput.value || '').trim();
        const st = String(filterStatus.value || 'all');
        const tp = String(filterType.value || 'all');
        const dateStart = String(filterDateStart.value || '').trim();
        const dateEnd = String(filterDateEnd.value || '').trim();
        const startFilterTs = dateStart ? parseTs(`${dateStart} 00:00:00`) : NaN;
        const endFilterTs = dateEnd ? parseTs(`${dateEnd} 23:59:59`) : NaN;

        const items = loadAllTasks();
        const rows = items.filter(it => {
            if (it?.needMarking !== true) return false;
            if (String(it?.runStatus || it?.status || '') === 'draft') return false;
            if (tp !== 'all' && String(it?.type || '') !== tp) return false;
            if (q) {
                const rawName = String(it?.name || '');
                const showName = displayNameOf(rawName);
                if (!rawName.includes(q) && !showName.includes(q)) return false;
            }
            const c = computeCounts(it);
            const isDone = c.pendingCount <= 0 && c.submittedCount > 0;
            if (st === 'unfinished' && isDone) return false;
            if (st === 'done' && c.pendingCount > 0) return false;
            if (st === 'done' && !isDone) return false;

            if (Number.isFinite(startFilterTs) || Number.isFinite(endFilterTs)) {
                const sTs = parseTs(it?.startAt);
                const eTs = parseTs(it?.endAt);
                const startOk = Number.isFinite(startFilterTs) ? (Number.isFinite(eTs) ? eTs >= startFilterTs : sTs >= startFilterTs) : true;
                const endOk = Number.isFinite(endFilterTs) ? (Number.isFinite(sTs) ? sTs <= endFilterTs : eTs <= endFilterTs) : true;
                if (!startOk || !endOk) return false;
            }
            return true;
        });

        tableBody.innerHTML = rows.map(it => {
            const people = Array.isArray(it?.people) ? it.people : [];
            people.forEach(ensurePersonMeta);
            const c = computeCounts(it);
            const timeText = `${String(it?.startAt || '--')} ~ ${String(it?.endAt || '--')}`;
            const reviewed = Math.max(0, c.submittedCount - c.pendingCount);
            const isDone = c.pendingCount <= 0 && c.submittedCount > 0;
            const taskStatus = isDone ? '已完成' : '未完成';
            const taskBadge = `<span class="am-status-badge ${isDone ? 'st-can_publish' : 'st-marking'}">${taskStatus}</span>`;
            const showName = displayNameOf(it?.name);
            const classText = formatSummaryList(people.map(p => p?.className));
            const majorText = formatSummaryList(people.map(p => p?.majorName));
            return `
                <tr data-tm-id="${String(it?.id || '')}">
                    <td>${showName}</td>
                    <td>${typeLabel(it?.type)}</td>
                    <td>${classText}</td>
                    <td>${majorText}</td>
                    <td>${timeText}</td>
                    <td>${c.pendingCount}/${reviewed}</td>
                    <td>${taskBadge}</td>
                    <td>
                        <button class="btn btn-outline btn-sm" type="button" data-tm-action="detail">查看</button>
                    </td>
                </tr>
            `;
        }).join('') || `
            <tr>
                <td colspan="8" style="color:rgba(17,17,17,.58);padding:16px 12px;">暂无阅卷任务。</td>
            </tr>
        `;
    };

    const getActiveAssessment = () => {
        const id = String(activeAssessmentId || '');
        if (!id) return null;
        const items = loadAllTasks();
        return items.find(x => String(x?.id || '') === id) || null;
    };

    const updateAssessment = (id, updater) => {
        const taskId = String(id || '');
        if (taskId.startsWith('hw-tm-')) {
            const items = loadHomeworkTaskStore().map(normalizeAssessmentItem);
            const idx = items.findIndex(x => String(x?.id || '') === taskId);
            if (idx < 0) return null;
            const next = updater(items[idx]);
            if (next) items[idx] = normalizeAssessmentItem(next);
            saveHomeworkTaskStore(items);
            return items[idx] || null;
        }
        const items = loadAssessmentStore().map(normalizeAssessmentItem);
        const idx = items.findIndex(x => String(x?.id || '') === taskId);
        if (idx < 0) return null;
        const next = updater(items[idx]);
        if (next) items[idx] = normalizeAssessmentItem(next);
        saveAssessmentStore(items);
        return items[idx] || null;
    };

    const computeNeedMarkingOfPaper = (paper) => {
        const qs = Array.isArray(paper?.questions) ? paper.questions : [];
        const flat = [];
        const walk = (q) => {
            if (!q) return;
            if (String(q.type || '') === 'material') {
                const subs = Array.isArray(q.subQuestions) ? q.subQuestions : [];
                subs.forEach(walk);
                if (subs.length) return;
            }
            flat.push(q);
        };
        qs.forEach(walk);
        return flat.some(q => !isObjectiveType(q?.type));
    };

    const ensureHomeworkTasks = () => {
        const homeworkItems = loadHomeworkItems();
        const paperMap = loadPaperMap();
        const store = loadHomeworkTaskStore();
        const byId = new Map(store.map(x => [String(x?.id || ''), x]));
        const demoPeople = [
            { id: 'stu-101', name: '陈一', className: '计应2303' },
            { id: 'stu-102', name: '周二', className: '计应2303' },
            { id: 'stu-103', name: '吴三', className: '计应2304' },
            { id: 'stu-104', name: '郑四', className: '计应2304' },
            { id: 'stu-105', name: '王五', className: '大数据2302' },
            { id: 'stu-106', name: '赵六', className: '大数据2302' }
        ];
        const buildPeople = (baseDateText) => {
            const base = String(baseDateText || '').trim();
            const st = ['submitted', 'to_mark', 'submitted', 'in_progress', 'not_started', 'not_started'];
            return demoPeople.map((p, idx) => {
                const status = st[idx] || 'not_started';
                const submittedAt = (status === 'submitted' || status === 'to_mark') && base ? `${base.replace(/\//g, '-')} 18:10` : '';
                return { ...p, status, ...(submittedAt ? { submittedAt } : {}) };
            });
        };

        const out = [];
        let changed = false;
        homeworkItems.forEach(hw => {
            const hwId = String(hw?.id || '').trim();
            const paperId = String(hw?.paperId || '').trim();
            if (!hwId || !paperId) return;
            const paper = paperMap?.[paperId] || null;
            const needMarking = paper ? computeNeedMarkingOfPaper(paper) : true;
            if (!needMarking) return;
            const id = `hw-tm-${hwId}`;
            const existing = byId.get(id);
            const base = existing && typeof existing === 'object' ? existing : {};
            const next = {
                ...base,
                id,
                homeworkId: hwId,
                name: String(hw?.name || '作业'),
                type: 'homework',
                runStatus: 'in_progress',
                scoreStatus: 'unpublished',
                status: 'in_progress',
                startAt: String(hw?.startAt || '--'),
                endAt: String(hw?.endAt || '--'),
                content: { testType: 'homework', testId: hwId, testName: String(hw?.name || ''), paperId },
                needMarking: true,
                markingCompleted: Boolean(base?.markingCompleted),
                graders: Array.isArray(hw?.graderIds) ? hw.graderIds.map(String).filter(Boolean) : [],
                createdAt: String(hw?.updatedAt || '')
            };
            if (!Array.isArray(next.people) || !next.people.length) next.people = buildPeople(hw?.updatedAt);
            next.tmPaper = paper || next.tmPaper;
            out.push(next);

            if (!existing) changed = true;
            if (existing) {
                const sameName = String(existing.name || '') === String(next.name || '');
                const samePaper = String(existing?.content?.paperId || '') === String(next?.content?.paperId || '');
                const sameGraders = JSON.stringify(existing.graders || []) === JSON.stringify(next.graders || []);
                if (!sameName || !samePaper || !sameGraders) changed = true;
            }
        });
        if (!changed && out.length === store.length) return;
        saveHomeworkTaskStore(out);
    };

    ensureHomeworkTasks();

    const loadAllTasks = () => {
        ensureHomeworkTasks();
        const assessments = loadAssessmentStore().map(normalizeAssessmentItem);
        const homeworks = loadHomeworkTaskStore().map(normalizeAssessmentItem);
        return assessments.concat(homeworks);
    };

    const getPendingStudents = (it) => {
        const people = Array.isArray(it?.people) ? it.people : [];
        return people.filter(p => getPeopleUiStatus(it, p) === 'to_review');
    };

    const getSubmittedStudents = (it) => {
        const people = Array.isArray(it?.people) ? it.people : [];
        return people.filter(p => {
            const s = String(p?.status || '');
            return s === 'submitted' || s === 'to_mark';
        });
    };

    const getActiveStudent = (it) => {
        const people = Array.isArray(it?.people) ? it.people : [];
        if (!activeStudentId) {
            const first = (workbenchMode === 'view' ? getSubmittedStudents(it)[0] : getPendingStudents(it)[0]) || null;
            activeStudentId = first ? String(first.id || '') : '';
        }
        return people.find(p => String(p?.id || '') === String(activeStudentId || '')) || null;
    };

    const computeObjectiveAuto = (p, q) => {
        const qid = String(q?.id || '');
        const ans = p?.tmAnswers?.[qid];
        if (!ans) return 0;
        try {
            return window.ScoringEngine?.scoreObjectiveQuestion?.(q, ans.value) || 0;
        } catch {
            return 0;
        }
    };

    const computeTotals = (it, p) => {
        const paper = ensurePaper(it);
        ensurePersonAnswers(it, p);
        const obj = paper.questions.filter(q => isObjectiveType(q.type)).reduce((s, q) => s + computeObjectiveAuto(p, q), 0);
        const round1 = (n) => Math.round(Number(n || 0) * 10) / 10;
        const sub = paper.questions.filter(q => !isObjectiveType(q.type)).reduce((s, q) => {
            const mark = p?.tmMarks?.[String(q.id || '')];
            const v = Number(mark?.score);
            return s + (Number.isFinite(v) ? v : 0);
        }, 0);
        const total = obj + sub;
        return { objective: round1(obj), subjective: round1(sub), total: round1(total) };
    };

    const personStatusLabel = (it, p) => {
        const ui = getPeopleUiStatus(it, p);
        if (ui === 'to_review') return '待批阅';
        if (ui === 'done') return '完成';
        return '待提交';
    };

    const getPersonScore = (it, p) => {
        const s = Number(p?.score);
        if (Number.isFinite(s)) return Math.round(s * 10) / 10;
        const ui = getPeopleUiStatus(it, p);
        if (ui === 'unfinished') return 0;
        return computeTotals(it, p).total;
    };

    const fmtSubmit = (it, p) => {
        const t = String(p?.submittedAt || '').trim();
        return t || '--';
    };

    const renderDetail = () => {
        const it = getActiveAssessment();
        if (!it) {
            showList();
            return;
        }
        detailTitle.textContent = '阅卷详情';
        detailMeta.textContent = '';

        const c0 = computeCounts(it);
        const reviewed0 = Math.max(0, c0.submittedCount - c0.pendingCount);
        detailInfo.innerHTML = `
            <div class="paper-kpi-row" style="margin-bottom:0;flex-wrap:wrap;">
                <div class="paper-kpi" style="min-width:240px;">
                    <div class="paper-kpi-label">测评名称</div>
                    <div class="paper-kpi-value" style="font-size:14px;">${String(it?.name || '--')}</div>
                </div>
                <div class="paper-kpi">
                    <div class="paper-kpi-label">类型</div>
                    <div class="paper-kpi-value" style="font-size:14px;">${typeLabel(it?.type)}</div>
                </div>
                <div class="paper-kpi" style="min-width:320px;">
                    <div class="paper-kpi-label">测评时间</div>
                    <div class="paper-kpi-value" style="font-size:14px;">${String(it?.startAt || '--')} ~ ${String(it?.endAt || '--')}</div>
                </div>
                <div class="paper-kpi">
                    <div class="paper-kpi-label">需批阅/已批阅</div>
                    <div class="paper-kpi-value" style="font-size:14px;">${c0.pendingCount}/${reviewed0}</div>
                </div>
            </div>
        `;

        const parseTs = (s) => {
            const v = String(s || '').trim();
            if (!v) return 0;
            const t = Date.parse(v.replace(/\//g, '-'));
            return Number.isFinite(t) ? t : 0;
        };

        const q = String(detailState.q || '').trim();
        const st = String(detailState.status || 'all');
        const sortKey = String(detailState.sortKey || 'submittedAt');
        const sortDir = String(detailState.sortDir || 'desc') === 'asc' ? 'asc' : 'desc';
        const dir = sortDir === 'asc' ? 1 : -1;

        const peopleAll = Array.isArray(it?.people) ? it.people.slice() : [];
        peopleAll.forEach(ensurePersonMeta);

        let people = peopleAll.slice();
        if (q) {
            people = people.filter(p => {
                const hay = `${String(p?.name || '')} ${String(p?.code || '')}`;
                return hay.includes(q);
            });
        }
        if (st !== 'all') {
            people = people.filter(p => {
                const ui = getPeopleUiStatus(it, p);
                if (st === 'to_review') return ui === 'to_review';
                if (st === 'done') return ui === 'done';
                if (st === 'unfinished') return ui === 'unfinished';
                return true;
            });
        }

        people.sort((a, b) => {
            if (sortKey === 'score') return (getPersonScore(it, a) - getPersonScore(it, b)) * dir;
            if (sortKey === 'status') return String(personStatusLabel(it, a)).localeCompare(String(personStatusLabel(it, b)), 'zh-CN') * dir;
            if (sortKey === 'submittedAt') return (parseTs(fmtSubmit(it, a)) - parseTs(fmtSubmit(it, b))) * dir;
            return String(a?.name || '').localeCompare(String(b?.name || ''), 'zh-CN') * dir;
        });

        const indEls = Array.from(detailPanel.querySelectorAll('[data-tm-ind]'));
        indEls.forEach(el => {
            const k = String(el.getAttribute('data-tm-ind') || '');
            el.classList.remove('asc', 'desc', 'none');
            if (!k) return;
            if (k === sortKey) el.classList.add(sortDir);
            else el.classList.add('none');
        });

        detailBody.innerHTML = people.map(p => {
            const ui = getPeopleUiStatus(it, p);
            const canMark = ui === 'to_review';
            const score = getPersonScore(it, p);
            const btnMark = canMark ? `<button class="btn btn-primary btn-sm" type="button" data-tm-s-action="mark" data-tm-sid="${String(p?.id || '')}">阅卷</button>` : '';
            const btnRegrade = ui === 'done' ? `<button class="btn btn-outline btn-sm" type="button" data-tm-s-action="regrade" data-tm-sid="${String(p?.id || '')}">重新批阅</button>` : '';
            return `
                <tr data-tm-stu="${String(p?.id || '')}">
                    <td>${String(p?.name || '--')}</td>
                    <td>${String(p?.code || '--')}</td>
                    <td>${String(score ?? '--')}</td>
                    <td>${personStatusLabel(it, p)}</td>
                    <td>${fmtSubmit(it, p)}</td>
                    <td style="text-align:right;">
                        <div style="display:flex;gap:10px;flex-wrap:wrap;justify-content:flex-end;">
                            <button class="btn btn-outline btn-sm" type="button" data-tm-s-action="view" data-tm-sid="${String(p?.id || '')}">查看阅卷</button>
                            ${btnRegrade}
                            ${btnMark}
                        </div>
                    </td>
                </tr>
            `;
        }).join('') || `<tr><td colspan="6" style="color:rgba(17,17,17,.58);padding:16px 12px;">暂无学生数据。</td></tr>`;
    };

    const scrollToQuestion = (qid) => {
        const id = String(qid || '');
        if (!id) return;
        const el = document.getElementById(`tm-q-${id}`);
        el?.scrollIntoView?.({ behavior: 'smooth', block: 'start' });
    };

    const renderAnswerCards = (it, p) => {
        const paper = ensurePaper(it);
        ensurePersonAnswers(it, p);
        const objective = paper.questions.filter(q => isObjectiveType(q.type));
        const subjective = paper.questions.filter(q => !isObjectiveType(q.type));

        const legendHtml = `
            <div class="tm-answer-legend">
                <div class="tm-legend-item"><span class="tm-legend-dot todo"></span><span>未得分</span></div>
                <div class="tm-legend-item"><span class="tm-legend-dot partial"></span><span>部分得分</span></div>
                <div class="tm-legend-item"><span class="tm-legend-dot done"></span><span>满分</span></div>
                <div class="tm-legend-item"><span class="tm-legend-dot pending"></span><span>待批阅</span></div>
            </div>
        `;

        const getObjState = (q) => {
            const qid = String(q?.id || '');
            const ans = p?.tmAnswers?.[qid];
            if (!ans) return 'pending';
            const got = computeObjectiveAuto(p, q);
            const max = Number(q?.score || 0);
            if (max > 0 && got >= max) return 'done';
            return 'todo';
        };

        const getSubState = (q) => {
            const qid = String(q?.id || '');
            const mark = p?.tmMarks?.[qid];
            const max = Number(q?.score || 0);
            const v = Number(mark?.score);
            if (!Number.isFinite(v)) return 'pending';
            if (max > 0 && v >= max) return 'done';
            if (v <= 0) return 'todo';
            return 'partial';
        };

        const renderTypeSections = (qs, kind, order) => {
            const byType = new Map();
            qs.forEach(q => {
                const t = String(q?.type || '');
                if (!byType.has(t)) byType.set(t, []);
                byType.get(t).push(q);
            });
            const keys = (order || []).filter(k => (byType.get(k) || []).length);
            return keys.map((typeKey) => {
                const list = byType.get(typeKey) || [];
                return `
                    <div class="tm-answer-section">
                        <div class="tm-answer-section-title">${getQuestionTypeLabel(typeKey)}</div>
                        <div class="tm-answer-grid">
                            ${list.map((q, idx) => {
                                const qid = String(q?.id || '');
                                const isCurrent = qid && qid === String(activeQuestionId || '');
                                const state = kind === 'obj' ? getObjState(q) : getSubState(q);
                                const cls = ['tm-answer-item', state, isCurrent ? 'current' : ''].filter(Boolean).join(' ');
                                const max = Number(q?.score || 0);
                                const tip = (() => {
                                    if (kind === 'obj') {
                                        const got = computeObjectiveAuto(p, q);
                                        const t = getQuestionTypeLabel(q.type);
                                        const flag = state === 'pending' ? '未作答' : (state === 'done' ? '满分' : '未得分');
                                        return `${t} · ${flag} · 得分 ${got}/${max}`;
                                    }
                                    const mark = p?.tmMarks?.[qid];
                                    const v = Number(mark?.score);
                                    const t = getQuestionTypeLabel(q.type);
                                    if (!Number.isFinite(v)) return `${t} · 待批阅 · 满分 ${max}`;
                                    return `${t} · 得分 ${v}/${max}`;
                                })();
                                return `<div class="${cls}" data-tm-q="${qid}" title="${tip}">${idx + 1}</div>`;
                            }).join('')}
                        </div>
                    </div>
                `;
            }).join('');
        };

        objectiveCard.innerHTML = `
            ${legendHtml}
            ${renderTypeSections(objective, 'obj', ['single', 'multi', 'judge', 'blank'])}
        `;
        subjectiveCard.innerHTML = `
            ${renderTypeSections(subjective, 'sub', ['essay', 'material'])}
        `;
    };

    const renderQuestions = (it, p) => {
        const paper = ensurePaper(it);
        ensurePersonAnswers(it, p);
        const uiStatus = getPeopleUiStatus(it, p);
        const canScore = uiStatus === 'to_review' && workbenchMode !== 'view';
        const attemptKey = `tmAttempt:${String(it?.id || '')}`;

        questionList.innerHTML = paper.questions.map((q, idx) => {
            const qid = String(q.id || '');
            const typeText = getQuestionTypeLabel(q.type);
            const ans = p.tmAnswers?.[qid];
            const isObj = isObjectiveType(q.type);
            const mark = p.tmMarks?.[qid];
            const markedScore = Number(mark?.score);
            const markedOk = Number.isFinite(markedScore);
            const isActive = qid && qid === String(activeQuestionId || '');
            const title = `第 ${idx + 1} 题`;

            const sysScore = isObj ? computeObjectiveAuto(p, q) : null;
            const answerText = (() => {
                if (!ans) return '--';
                if (isObj) return String(ans.value || '--');
                return String(ans.value || '--');
            })();
            const attachments = (String(q.type) === 'essay' && q.allowAttachmentUpload === true && window.AttachmentUtils)
                ? (Array.isArray(ans?.attachments) && ans.attachments.length ? ans.attachments : window.AttachmentUtils.getAttachments({ attemptKey, questionId: qid }))
                : [];
            const attachmentHtml = (String(q.type) === 'essay' && q.allowAttachmentUpload === true)
                ? `
                    <div style="margin-top:10px;padding:10px 12px;border:1px solid rgba(0,0,0,.08);border-radius:12px;background:rgba(0,0,0,.015);">
                        <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;">
                            <div style="font-weight:900;color:rgba(17,17,17,.82);">附件</div>
                            <div style="font-size:12px;color:rgba(17,17,17,.55);">最多 3 个 · 单个 ≤ 20MB</div>
                        </div>
                        <div style="margin-top:8px;display:flex;flex-direction:column;gap:8px;">
                            ${
                                attachments.length
                                    ? attachments.map(f => `
                                        <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;">
                                            <div style="min-width:0;">
                                                <div style="font-weight:900;color:rgba(17,17,17,.78);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;max-width:520px;">${String(f?.name || '')}</div>
                                                <div style="font-size:12px;color:rgba(17,17,17,.55);">${String(f?.ext || '').toUpperCase()} · ${window.AttachmentUtils?.formatSize?.(f?.size || 0) || ''}</div>
                                            </div>
                                            <button class="btn btn-outline btn-sm" type="button" data-tm-att-open="${String(f?.id || '')}" data-tm-att-q="${qid}">查看</button>
                                        </div>
                                    `).join('')
                                    : `<div style="font-size:12px;color:rgba(17,17,17,.55);">未上传附件</div>`
                            }
                        </div>
                    </div>
                `
                : '';

            return `
                <section class="tm-q-card ${isActive ? 'active' : ''}" id="tm-q-${qid}">
                    <div class="tm-q-top">
                        <div class="tm-q-left">
                            <span class="tm-q-no">${idx + 1}</span>
                            <span class="tm-q-title">${title}</span>
                        </div>
                        <div></div>
                    </div>
                    <div class="tm-q-fields">
                        ${q.type === 'material' ? `<div class="tm-q-field full"><div class="k">材料内容</div><div class="v tm-pre">${String(q.materialText || '--')}</div></div>` : ''}
                        <div class="tm-q-field full"><div class="k">题干</div><div class="v tm-pre">${String(q.stem || '--')}</div></div>
                        ${Array.isArray(q.options) && q.options.length ? `<div class="tm-q-field full"><div class="k">选项</div><div class="v tm-pre">${q.options.map(o => `${String(o.k || o.label || '')}. ${String(o.t || o.text || '')}`).join('\n')}</div></div>` : ''}
                        <div class="tm-q-field full"><div class="k">${isObj ? '正确答案' : '参考答案'}</div><div class="v tm-pre">${window.ScoringEngine?.getQuestionAnswerDisplay?.(q) || String(q.answer || '--')}</div></div>
                        <div class="tm-q-field full"><div class="k">解析</div><div class="v tm-pre">${String(q.explain || '--')}</div></div>
                        ${q.type === 'essay' ? `<div class="tm-q-field full"><div class="k">评判标准</div><div class="v tm-pre">${String(q.rubric || '--')}</div></div>` : ''}
                    </div>
                    <div class="tm-q-answer">
                        <div class="k">考生作答</div>
                        <div class="tm-pre">${answerText}</div>
                        ${attachmentHtml}
                        ${isObj ? `<div style="margin-top:8px;color:rgba(17,17,17,.55);font-size:12px;">系统评分：${sysScore}/${Number(q.score || 0)} 分</div>` : ''}
                        ${!isObj ? `<div style="margin-top:8px;color:rgba(17,17,17,.55);font-size:12px;" data-tm-score-text="${qid}">${markedOk ? `当前评分：${markedScore}/${Number(q.score || 0)} 分` : '当前评分：--'}</div>` : ''}
                    </div>
                    ${!isObj ? `
                        <div class="tm-q-mark">
                            <div class="tm-q-mark-label">主观题得分（0-${Number(q.score || 0)}）</div>
                            <input class="form-input tm-q-mark-input" type="number" min="0" max="${Number(q.score || 0)}" step="0.1" data-tm-input="score" data-tm-q="${qid}" value="${markedOk ? String(markedScore) : ''}" ${canScore ? '' : 'disabled'}>
                        </div>
                    ` : ''}
                </section>
            `;
        }).join('');
    };

    const renderWorkbench = () => {
        const it = getActiveAssessment();
        if (!it) {
            showList();
            return;
        }
        workbenchTitle.textContent = `${workbenchMode === 'view' ? '阅卷详情' : '阅卷工作台'}`;
        workbenchMeta.textContent = '';
        workbenchMeta.style.display = 'none';
        ensurePaper(it);

        const p = getActiveStudent(it);
        if (!p) {
            candidateTitle.textContent = '暂无待批阅考生';
            candidateMeta.textContent = '该测评暂无需要人工批阅的考生。';
            questionList.innerHTML = '';
            objectiveCard.innerHTML = '';
            subjectiveCard.innerHTML = '';
            finishReviewBtn.disabled = true;
            finishNextBtn.disabled = true;
            finishNextBtn.style.display = 'none';
            finishReviewBtn.style.display = 'none';
            return;
        }
        ensurePersonMeta(p);
        ensurePersonAnswers(it, p);
        const uiStatus = getPeopleUiStatus(it, p);
        const totals = computeTotals(it, p);
        const pendingCount = getPendingStudents(it).length;

        candidateTitle.textContent = `${String(p?.name || '')} · ${peopleStatusLabel(uiStatus)}`;
        candidateMeta.textContent = `学号 ${String(p?.code || '--')} · ${String(p?.className || '--')} · ${String(p?.majorName || '--')} · 当前得分（暂存）${totals.total}`;

        if (!activeQuestionId) {
            const firstSub = ensurePaper(it).questions.find(q => !isObjectiveType(q.type))?.id;
            activeQuestionId = String(firstSub || '');
        }

        renderQuestions(it, p);
        renderAnswerCards(it, p);

        const canFinish = uiStatus === 'to_review';
        finishReviewBtn.disabled = !canFinish;
        finishNextBtn.disabled = !canFinish;
        finishNextBtn.style.display = pendingCount > 1 ? '' : 'none';
        finishReviewBtn.textContent = pendingCount <= 1 ? '完成批阅并返回' : '完成批阅';
        finishReviewBtn.style.display = workbenchMode === 'view' ? 'none' : '';
        finishNextBtn.style.display = workbenchMode === 'view' ? 'none' : (pendingCount > 1 ? '' : 'none');
    };

    const gotoNextPending = () => {
        const it = getActiveAssessment();
        if (!it) return;
        const pending = getPendingStudents(it);
        if (!pending.length) {
            activeStudentId = '';
            activeQuestionId = '';
            renderWorkbench();
            return;
        }
        const cur = String(activeStudentId || '');
        const idx = pending.findIndex(p => String(p?.id || '') === cur);
        const next = pending[(idx >= 0 ? idx + 1 : 0) % pending.length];
        activeStudentId = String(next?.id || '');
        activeQuestionId = '';
        renderWorkbench();
    };

    filterStatus.addEventListener('change', () => renderList());
    filterType.addEventListener('change', () => renderList());
    filterDateStart.addEventListener('change', () => renderList());
    filterDateEnd.addEventListener('change', () => renderList());
    searchBtn.addEventListener('click', () => renderList());
    searchInput.addEventListener('keydown', (e) => { if (e.key === 'Enter') renderList(); });
    resetBtn.addEventListener('click', () => {
        filterStatus.value = 'all';
        filterType.value = 'all';
        filterDateStart.value = '';
        filterDateEnd.value = '';
        searchInput.value = '';
        renderList();
    });

    const applyDetailFilters = () => {
        detailState.q = String(detailSearchInput.value || '').trim();
        detailState.status = String(detailFilterStatus.value || 'all');
        renderDetail();
    };

    detailSearchBtn.addEventListener('click', () => applyDetailFilters());
    detailSearchInput.addEventListener('keydown', (e) => { if (e.key === 'Enter') applyDetailFilters(); });
    detailFilterStatus.addEventListener('change', () => applyDetailFilters());
    detailResetBtn.addEventListener('click', () => {
        detailState.q = '';
        detailState.status = 'all';
        detailSearchInput.value = '';
        detailFilterStatus.value = 'all';
        renderDetail();
    });

    const flushPendingMarks = () => {
        const it = getActiveAssessment();
        if (!it) return;
        const sid = String(activeStudentId || '');
        if (!sid) return;
        const nextMarks = Array.from(pendingMarkScores.entries())
            .filter(([, v]) => Number.isFinite(Number(v)))
            .map(([k, v]) => [String(k), Number(v)]);
        if (!nextMarks.length) return;
        updateAssessment(it.id, (cur) => {
            const next = { ...(cur || {}) };
            const nextPeople = Array.isArray(next.people) ? next.people.slice() : [];
            const pi = nextPeople.findIndex(x => String(x?.id || '') === sid);
            if (pi >= 0) {
                const person = { ...nextPeople[pi] };
                if (!person.tmMarks || typeof person.tmMarks !== 'object') person.tmMarks = {};
                nextMarks.forEach(([qid, score]) => {
                    person.tmMarks[qid] = { score: Math.round(score * 10) / 10 };
                });
                nextPeople[pi] = person;
            }
            next.people = nextPeople;
            return next;
        });
    };

    const buildDraftScores = (it, p) => {
        const paper = ensurePaper(it);
        const out = {};
        (paper.questions || []).filter(q => !isObjectiveType(q.type)).forEach((q) => {
            const qid = String(q?.id || '');
            if (!qid) return;
            const v = Number(p?.tmMarks?.[qid]?.score);
            if (!Number.isFinite(v)) return;
            out[qid] = Math.round(v * 10) / 10;
        });
        return out;
    };

    const persistDraftToBackend = async () => {
        // 阅卷工作台的“延迟保存”：将当前主观题评分保存到后端 attempt.markingScoresJson，但不改变任务状态（pending 仍为待批阅）。
        const it = getActiveAssessment();
        if (!it) return;
        const p = getActiveStudent(it);
        if (!p) return;
        const taskId = p?.tmTaskId;
        if (!taskId) return;
        if (workbenchMode === 'view') return;
        if (getPeopleUiStatus(it, p) !== 'to_review') return;

        const graderId = Array.isArray(it.graders) && it.graders.length ? String(it.graders[0]) : 'tch-001';
        const scores = buildDraftScores(it, p);
        await apiRequest(`/api/marking-tasks/${encodeURIComponent(String(taskId))}/draft`, {
            method: 'POST',
            body: JSON.stringify({ graderId, scores })
        });
    };

    const clearPendingTimers = () => {
        Array.from(scoreSaveTimers.values()).forEach(t => { try { clearTimeout(t); } catch { } });
        scoreSaveTimers.clear();
        pendingMarkScores.clear();
        hasUnsavedMarkChanges = false;
    };

    const doBackToStudentList = () => {
        const id = String(activeAssessmentId || '');
        if (id) showDetail(id);
        else showList();
    };

    const openBackConfirm = () => {
        if (backConfirmBody) {
            backConfirmBody.textContent = hasUnsavedMarkChanges
                ? '当前存在未保存的评分修改，是否保存后返回学生列表？'
                : '是否保存后返回学生列表？';
        }
        backConfirmModal.classList.remove('hidden');
    };
    const closeBackConfirm = () => {
        backConfirmModal.classList.add('hidden');
    };

    workbenchBack.addEventListener('click', () => {
        if (workbenchMode !== 'view') {
            openBackConfirm();
            return;
        }
        doBackToStudentList();
    });
    backConfirmClose.addEventListener('click', closeBackConfirm);
    backConfirmCancel.addEventListener('click', closeBackConfirm);
    backConfirmModal.addEventListener('click', (e) => { if (e.target === backConfirmModal) closeBackConfirm(); });
    backConfirmDiscard.addEventListener('click', () => {
        closeBackConfirm();
        clearPendingTimers();
        doBackToStudentList();
    });
    backConfirmSave.addEventListener('click', async () => {
        closeBackConfirm();
        Array.from(scoreSaveTimers.values()).forEach(t => { try { clearTimeout(t); } catch { } });
        scoreSaveTimers.clear();
        flushPendingMarks();
        pendingMarkScores.clear();
        try {
            await persistDraftToBackend();
            hasUnsavedMarkChanges = false;
            doBackToStudentList();
        } catch (e) {
            toast(`保存失败：${e?.message || e}`, 'error');
            hasUnsavedMarkChanges = true;
        }
    });
    detailBack.addEventListener('click', () => showList());

    view.addEventListener('click', (e) => {
        const detailBtn = e.target.closest?.('[data-tm-action="detail"]');
        if (detailBtn) {
            const row = detailBtn.closest('tr[data-tm-id]');
            const id = row?.getAttribute('data-tm-id') || '';
            if (!id) return;
            showDetail(id);
            return;
        }

        const sortTh = e.target?.closest?.('.am-sortable[data-tm-sort]');
        if (sortTh && !detailPanel.classList.contains('hidden')) {
            const key = String(sortTh.getAttribute('data-tm-sort') || '');
            if (!key) return;
            if (detailState.sortKey === key) {
                detailState.sortDir = detailState.sortDir === 'asc' ? 'desc' : 'asc';
            } else {
                detailState.sortKey = key;
                detailState.sortDir = key === 'submittedAt' ? 'desc' : 'asc';
            }
            renderDetail();
            return;
        }

        const attBtn = e.target.closest?.('[data-tm-att-open]');
        if (attBtn) {
            const fid = String(attBtn.getAttribute('data-tm-att-open') || '');
            const qid = String(attBtn.getAttribute('data-tm-att-q') || '');
            const it = getActiveAssessment();
            if (!it || !fid || !qid || !window.AttachmentUtils) return;
            const attemptKey = `tmAttempt:${String(it.id || '')}`;
            const res = window.AttachmentUtils.openFile({ attemptKey, questionId: qid, fileId: fid });
            if (!res.ok) window.UiDialog?.toast?.('附件内容仅在本次会话中可预览', { type: 'warning' });
            return;
        }

        const qBtn = e.target.closest?.('.tm-answer-item[data-tm-q]');
        if (qBtn) {
            const qid = String(qBtn.getAttribute('data-tm-q') || '');
            if (!qid) return;
            activeQuestionId = qid;
            renderWorkbench();
            scrollToQuestion(qid);
            return;
        }

        const sAction = e.target.closest?.('[data-tm-s-action]');
        if (sAction) {
            const a = String(sAction.getAttribute('data-tm-s-action') || '');
            const sid = String(sAction.getAttribute('data-tm-sid') || '');
            if (!sid) return;
            const it = getActiveAssessment();
            if (!it) return;
            if (a === 'view') showWorkbench(it.id, 'view', sid);
            if (a === 'mark') showWorkbench(it.id, 'mark', sid);
            if (a === 'regrade') {
                (async () => {
                    const person = Array.isArray(it.people) ? it.people.find(x => String(x?.id || '') === sid) : null;
                    const taskId = person?.tmTaskId;
                    if (taskId) {
                        try {
                            await apiRequest(`/api/marking-tasks/${encodeURIComponent(String(taskId))}/reset`, { method: 'POST' });
                        } catch (e) {
                            toast(`重新批阅失败：${e?.message || e}`, 'error');
                            return;
                        }
                    }
                    updateAssessment(it.id, (cur) => {
                        const next = { ...(cur || {}) };
                        const nextPeople = Array.isArray(next.people) ? next.people.slice() : [];
                        const pi = nextPeople.findIndex(x => String(x?.id || '') === sid);
                        if (pi >= 0) {
                            const p0 = { ...nextPeople[pi] };
                            p0.reviewed = false;
                            p0.marked = false;
                            p0.score = undefined;
                            p0.tmMarks = {};
                            nextPeople[pi] = p0;
                        }
                        next.people = nextPeople;
                        next.markingCompleted = false;
                        return next;
                    });
                    syncBackendMarkingTasksIntoAssessments().catch(() => { });
                    showWorkbench(it.id, 'mark', sid);
                })();
            }
            return;
        }
    });

    const refreshCandidateMetaAndCards = () => {
        const it = getActiveAssessment();
        if (!it) return;
        const p = getActiveStudent(it);
        if (!p) return;
        ensurePersonMeta(p);
        ensurePersonAnswers(it, p);
        const uiStatus = getPeopleUiStatus(it, p);
        const totals = computeTotals(it, p);
        candidateTitle.textContent = `${String(p?.name || '')} · ${peopleStatusLabel(uiStatus)}`;
        candidateMeta.textContent = `学号 ${String(p?.code || '--')} · ${String(p?.className || '--')} · ${String(p?.majorName || '--')} · 当前得分（暂存）${totals.total}`;
        renderAnswerCards(it, p);
    };

    view.addEventListener('input', (e) => {
        const t = e.target;
        if (!(t instanceof HTMLInputElement)) return;
        if (t.getAttribute('data-tm-input') !== 'score') return;
        const it = getActiveAssessment();
        if (!it) return;
        const p = getActiveStudent(it);
        if (!p) return;
        if (workbenchMode === 'view') return;
        if (getPeopleUiStatus(it, p) !== 'to_review') return;

        const qid = String(t.getAttribute('data-tm-q') || '');
        if (!qid) return;
        const paper = ensurePaper(it);
        const q = paper.questions.find(x => String(x.id || '') === qid) || null;
        if (!q || isObjectiveType(q.type)) return;
        const max = Number(q.score || 0);
        const score = Number(t.value ?? '');
        if (String(t.value ?? '').trim() === '') {
            scoreSaveTimers.get(qid) && clearTimeout(scoreSaveTimers.get(qid));
            scoreSaveTimers.delete(qid);
            pendingMarkScores.delete(qid);
            hasUnsavedMarkChanges = scoreSaveTimers.size > 0 || pendingMarkScores.size > 0;
            return;
        }
        if (!Number.isFinite(score) || score < 0 || score > max) return;

        pendingMarkScores.set(qid, score);
        hasUnsavedMarkChanges = true;
        scoreSaveTimers.get(qid) && clearTimeout(scoreSaveTimers.get(qid));
        const timer = setTimeout(() => {
            const round1 = (n) => Math.round(Number(n || 0) * 10) / 10;
            const useScore = pendingMarkScores.get(qid);
            if (!Number.isFinite(Number(useScore))) return;
            updateAssessment(it.id, (cur) => {
                const next = { ...(cur || {}) };
                const nextPeople = Array.isArray(next.people) ? next.people.slice() : [];
                const pi = nextPeople.findIndex(x => String(x?.id || '') === String(activeStudentId || ''));
                if (pi >= 0) {
                    const person = { ...nextPeople[pi] };
                    if (!person.tmMarks || typeof person.tmMarks !== 'object') person.tmMarks = {};
                    person.tmMarks[qid] = { score: round1(useScore) };
                    nextPeople[pi] = person;
                }
                next.people = nextPeople;
                return next;
            });

            const scoreText = document.querySelector(`[data-tm-score-text="${qid}"]`);
            if (scoreText) scoreText.textContent = `当前评分：${round1(useScore)}/${max} 分`;
            refreshCandidateMetaAndCards();
            persistDraftToBackend().catch((e) => {
                toast(`评分保存失败：${e?.message || e}`, 'warning');
            });
            scoreSaveTimers.delete(qid);
            pendingMarkScores.delete(qid);
            hasUnsavedMarkChanges = scoreSaveTimers.size > 0 || pendingMarkScores.size > 0;
        }, 450);
        scoreSaveTimers.set(qid, timer);
    });

    view.addEventListener('change', (e) => {
        const t = e.target;
        if (!(t instanceof HTMLInputElement)) return;
        if (t.getAttribute('data-tm-input') !== 'score') return;
        const it = getActiveAssessment();
        if (!it) return;
        const p = getActiveStudent(it);
        if (!p) return;
        if (workbenchMode === 'view') return;
        if (getPeopleUiStatus(it, p) !== 'to_review') return;

        const qid = String(t.getAttribute('data-tm-q') || '');
        if (!qid) return;
        const paper = ensurePaper(it);
        const q = paper.questions.find(x => String(x.id || '') === qid) || null;
        if (!q || isObjectiveType(q.type)) return;
        const max = Number(q.score || 0);
        const raw = String(t.value ?? '').trim();
        if (!raw) return;
        const score = Number(raw);
        if (!Number.isFinite(score) || score < 0 || score > max) {
            toast(`请输入 0-${max} 的得分`, 'warning');
        }
    });

    const finishReview = async (goNext) => {
        const it = getActiveAssessment();
        if (!it) return;
        const p = getActiveStudent(it);
        if (!p) return;
        if (workbenchMode === 'view') return;
        if (getPeopleUiStatus(it, p) !== 'to_review') return;

        Array.from(scoreSaveTimers.values()).forEach(t => { try { clearTimeout(t); } catch { } });
        scoreSaveTimers.clear();
        flushPendingMarks();
        pendingMarkScores.clear();
        hasUnsavedMarkChanges = false;

        const paper = ensurePaper(it);
        ensurePersonAnswers(it, p);
        const subjective = paper.questions.filter(q => !isObjectiveType(q.type));
        const missing = subjective.filter(q => {
            const qid = String(q.id || '');
            const mark = p?.tmMarks?.[qid];
            return !(mark && Number.isFinite(Number(mark.score)));
        });
        if (missing.length) {
            const first = String(missing[0].id || '');
            activeQuestionId = first;
            toast(`还有 ${missing.length} 道主观题未评分`, 'warning');
            renderWorkbench();
            scrollToQuestion(first);
            return;
        }

        const taskId = p?.tmTaskId;
        if (taskId) {
            const scores = {};
            subjective.forEach(q => {
                const qid = String(q.id || '');
                const mark = p?.tmMarks?.[qid];
                if (!qid) return;
                scores[qid] = Number(mark?.score) || 0;
            });
            try {
                const graderId = Array.isArray(it.graders) && it.graders.length ? String(it.graders[0]) : 'tch-001';
                await apiRequest(`/api/marking-tasks/${encodeURIComponent(String(taskId))}/submit`, {
                    method: 'POST',
                    body: JSON.stringify({
                        graderId,
                        scores
                    })
                });
            } catch (e) {
                toast(`提交阅卷失败：${e?.message || e}`, 'error');
                return;
            }
        }

        const totals = computeTotals(it, p);
        const round1 = (n) => Math.round(Number(n || 0) * 10) / 10;
        updateAssessment(it.id, (cur) => {
            const next = { ...(cur || {}) };
            const nextPeople = Array.isArray(next.people) ? next.people.slice() : [];
            const pi = nextPeople.findIndex(x => String(x?.id || '') === String(activeStudentId || ''));
            if (pi >= 0) {
                nextPeople[pi] = { ...nextPeople[pi], reviewed: true, marked: true, score: round1(totals.total) };
            }
            next.people = nextPeople;
            const stillPending = nextPeople.some(x => getPeopleUiStatus(next, x) === 'to_review');
            if (!stillPending) next.markingCompleted = true;
            return next;
        });

        toast('已完成批阅', 'success');
        syncBackendMarkingTasksIntoAssessments().catch(() => { });
        if (goNext) {
            gotoNextPending();
            return;
        }
        showDetail(it.id);
    };

    finishReviewBtn.addEventListener('click', () => { finishReview(false); });
    finishNextBtn.addEventListener('click', () => { finishReview(true); });

    syncBackendMarkingTasksIntoAssessments().finally(() => showList());
}

function initReportCenter() {
    const view = document.getElementById('view-report-center');
    if (!view) return;

    const listPanel = document.getElementById('rc-list-panel');
    const detailPanel = document.getElementById('rc-detail-panel');
    const tableBody = document.getElementById('rc-table-body');
    const statusFilter = document.getElementById('rc-filter-status');
    const searchInput = document.getElementById('rc-search-input');
    const searchBtn = document.getElementById('rc-search-btn');
    const resetBtn = document.getElementById('rc-reset-btn');
    const createBtn = document.getElementById('rc-create-btn');

    const detailTitle = document.getElementById('rc-detail-title');
    const detailMeta = document.getElementById('rc-detail-meta');
    const detailBack = document.getElementById('rc-detail-back');
    const detailIssue = document.getElementById('rc-detail-issue');
    const detailDownload = document.getElementById('rc-detail-download');
    const detailRecords = document.getElementById('rc-detail-records');
    const previewBox = document.getElementById('rc-preview-box');

    const wizardModal = document.getElementById('rc-wizard-modal');
    const wizardClose = document.getElementById('rc-wizard-close');
    const wizardPrev = document.getElementById('rc-wizard-prev');
    const wizardNext = document.getElementById('rc-wizard-next');
    const wizardStepTabs = Array.from(wizardModal?.querySelectorAll?.('[data-rc-step]') || []);
    const wizardStepPanels = new Map([1, 2, 3, 4, 5, 6].map(n => [n, document.getElementById(`rc-step-${n}`)]));

    const issueModal = document.getElementById('rc-issue-modal');
    const issueClose = document.getElementById('rc-issue-close');
    const issueCancel = document.getElementById('rc-issue-cancel');
    const issueConfirm = document.getElementById('rc-issue-confirm');
    const issueBody = document.getElementById('rc-issue-body');

    if (!listPanel || !detailPanel || !tableBody || !statusFilter || !searchInput || !resetBtn || !createBtn) return;
    if (!wizardModal || !wizardPrev || !wizardNext) return;

    const pad2 = (n) => String(n).padStart(2, '0');
    const fmtNow = () => {
        const d = new Date();
        return `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())} ${pad2(d.getHours())}:${pad2(d.getMinutes())}`;
    };
    const statusLabel = (s) => {
        const map = { unissued: '未发放', issued: '已发放', failed: '生成失败' };
        return map[s] || '未发放';
    };
    const typeLabel = (t) => {
        const map = { job: '岗位类报告', regular: '常规报告', personality: '性格报告' };
        return map[t] || '岗位类报告';
    };

    const escapeHtml = (v) => {
        const s = v == null ? '' : String(v);
        return s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
    };

    const buildJobReportPreviewHtml = (it) => {
        const title = `${String(it?.name || '报告预览')}`;
        const modules = Array.isArray(it?.modules) ? it.modules : [];
        const privacy = it?.privacy || {};
        const mask = !!privacy.mask;
        const includeRanking = !!privacy.includeRanking;
        const renderRanking = (enabled) => {
            if (!enabled) return '';
            if (!includeRanking) {
                return `
                    <section class="paper-report-card">
                        <div class="paper-report-card-title">个人榜单</div>
                        <div style="padding:14px;line-height:1.8;color:rgba(17,17,17,.72);">已关闭：隐私开关未开启“含个人榜单”。</div>
                    </section>
                `;
            }
            const rows = [
                { name: mask ? '同学A' : '张三', score: 92 },
                { name: mask ? '同学B' : '李四', score: 88 },
                { name: mask ? '同学C' : '王五', score: 84 },
                { name: mask ? '同学D' : '赵六', score: 79 }
            ];
            return `
                <section class="paper-report-card">
                    <div class="paper-report-card-title">个人榜单</div>
                    <div style="padding:14px;">
                        <table class="data-table">
                            <thead>
                                <tr><th>排名</th><th>姓名</th><th>得分</th></tr>
                            </thead>
                            <tbody>
                                ${rows.map((r, idx) => `<tr><td>${idx + 1}</td><td>${escapeHtml(r.name)}</td><td>${r.score}</td></tr>`).join('')}
                            </tbody>
                        </table>
                    </div>
                </section>
            `;
        };
        const renderSummary = (enabled) => {
            if (!enabled) return '';
            return `
                <section class="paper-report-card">
                    <div class="paper-report-card-title">AI 综合点评</div>
                    <div class="paper-report-ai paper-report-ai-full">
                        <div class="paper-report-ai-head">
                            <i class="ri-sparkling-2-line"></i>
                            <span>职业规划与补短板建议</span>
                        </div>
                        <div class="paper-report-ai-body">
                            <div style="line-height:1.9;color:rgba(17,17,17,.74);">
                                <div>优势：对典型业务场景的拆解与归纳较强，能够快速定位关键指标。</div>
                                <div>短板：在复杂题型的过程表达与复盘方法上仍可加强。</div>
                                <div>建议：每周固定 3 次专项练习 + 1 次错题复盘 + 1 次小项目验证，4 周后复测对比提升。</div>
                            </div>
                        </div>
                    </div>
                </section>
            `;
        };
        const renderAbility = (enabled) => {
            if (!enabled) return '';
            // 优先使用后端计算结果（岗位技能测评：attemptDetail.jobFit/byDim），无数据时再用兜底展示。
            const byDim = Array.isArray(report?.jobFit?.byDim) ? report.jobFit.byDim : [];
            const bars = byDim.length ? byDim.map(d => ({
                name: String(d?.dim || ''),
                v: Math.round(Number(d?.pct != null ? d.pct : d?.fit) || 0)
            })).filter(b => b.name) : [
                { name: '专业知识', v: 0 },
                { name: '实操能力', v: 0 },
                { name: '问题解决', v: 0 },
                { name: '沟通协作', v: 0 }
            ];
            const radarSvg = (() => {
                const items = bars.slice(0, 6);
                const n = items.length;
                if (!n) return '';
                const cx = 130;
                const cy = 130;
                const r = 92;
                const pts = items.map((it, i) => {
                    const ang = (-Math.PI / 2) + (i * 2 * Math.PI / n);
                    const rr = r * Math.max(0, Math.min(100, Number(it.v) || 0)) / 100;
                    return [cx + Math.cos(ang) * rr, cy + Math.sin(ang) * rr];
                });
                const poly = pts.map(p => `${p[0].toFixed(2)},${p[1].toFixed(2)}`).join(' ');
                return `
                    <svg width="260" height="260" viewBox="0 0 260 260">
                        <circle cx="${cx}" cy="${cy}" r="${r}" fill="rgba(0,0,0,.02)" stroke="rgba(0,0,0,.10)"/>
                        <circle cx="${cx}" cy="${cy}" r="${r * 0.66}" fill="none" stroke="rgba(0,0,0,.08)"/>
                        <circle cx="${cx}" cy="${cy}" r="${r * 0.33}" fill="none" stroke="rgba(0,0,0,.08)"/>
                        <polygon points="${poly}" fill="rgba(91,140,255,.22)" stroke="rgba(91,140,255,.75)" stroke-width="2"/>
                    </svg>
                `;
            })();
            return `
                <section class="paper-report-card">
                    <div class="paper-report-card-title">核心画像</div>
                    <div class="paper-report-core">
                        <div class="paper-report-radar">
                            <div class="paper-report-block-title">人岗匹配雷达图</div>
                            <div class="paper-report-radar-shell">
                                ${radarSvg || `<div style="height:260px;border-radius:14px;border:1px dashed rgba(0,0,0,.14);background:rgba(0,0,0,.02);display:flex;align-items:center;justify-content:center;color:rgba(17,17,17,.55);">暂无雷达数据</div>`}
                            </div>
                        </div>
                        <div class="paper-report-bars">
                            <div class="paper-report-block-title">能力维度详解</div>
                            <div class="paper-report-bar-list">
                                ${bars.map(b => `
                                    <div class="paper-report-bar">
                                        <div class="paper-report-bar-name">${escapeHtml(b.name)}</div>
                                        <div class="paper-report-bar-track"><i style="width:${b.v}%"></i></div>
                                        <div class="paper-report-bar-value">${b.v}</div>
                                    </div>
                                `).join('')}
                            </div>
                            <div class="paper-report-tags">
                                <span>岗位胜任力仅岗位技能测评展示</span>
                                <span>维度取自后端 jobFit.byDim</span>
                            </div>
                        </div>
                    </div>
                </section>
            `;
        };

        const moduleHtml = modules.map(m => {
            const enabled = !!m.enabled;
            if (m.key === 'summary') return renderSummary(enabled);
            if (m.key === 'ability') return renderAbility(enabled);
            if (m.key === 'ranking') return renderRanking(enabled);
            return '';
        }).join('');

        return `<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>${escapeHtml(title)}</title>
<link rel="stylesheet" href="css/reset.css">
<link rel="stylesheet" href="css/variables.css">
<link rel="stylesheet" href="css/content.css">
<link rel="stylesheet" href="css/paper-report.css">
<link href="https://cdn.jsdelivr.net/npm/remixicon@3.5.0/fonts/remixicon.css" rel="stylesheet">
</head>
<body style="margin:0;background:#f6f7fb;">
<div class="paper-report" style="max-width:1100px;margin:0 auto;padding:16px;">
    <section class="paper-report-card">
        <div class="paper-report-card-title">报告概览</div>
        <div style="padding:14px;line-height:1.8;color:rgba(17,17,17,.74);">
            <div><b>报告名称</b>：${escapeHtml(title)}</div>
            <div><b>类型</b>：${escapeHtml(typeLabel(it?.type))}</div>
            <div><b>隐私</b>：脱敏=${mask ? '开' : '关'}；含榜单=${includeRanking ? '开' : '关'}</div>
            <div><b>数据范围</b>：测评项目=${escapeHtml(Array.isArray(it?.selectedAssessmentIds) ? it.selectedAssessmentIds.join(', ') : '--')}；合并口径=${escapeHtml(it?.mergePolicy || '--')}</div>
            <div><b>组织范围</b>：${escapeHtml(it?.orgScope?.type || '--')} / ${escapeHtml(it?.orgScope?.value || '--')}</div>
        </div>
    </section>
    ${moduleHtml || `
        <section class="paper-report-card">
            <div class="paper-report-card-title">空预览</div>
            <div style="padding:14px;line-height:1.8;color:rgba(17,17,17,.74);">当前模板未启用任何模块。</div>
        </section>
    `}
</div>
</body>
</html>`;
    };

    const buildPersonalityReportPreviewHtml = (it) => {
        const title = `${String(it?.name || '报告预览')}`;
        const modules = Array.isArray(it?.modules) ? it.modules : [];
        const privacy = it?.privacy || {};
        const mask = !!privacy.mask;
        const includeRanking = !!privacy.includeRanking;
        const showSummary = modules.find(m => m.key === 'summary')?.enabled !== false;
        const showRiasec = modules.find(m => m.key === 'riasec')?.enabled !== false;
        const nameText = mask ? '学生' : '张三';
        const top = ['R 现实型', 'S 社会型', 'E 企业型'];
        return `<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>${escapeHtml(title)}</title>
<link rel="stylesheet" href="css/reset.css">
<link rel="stylesheet" href="css/variables.css">
<link rel="stylesheet" href="css/content.css">
<link href="https://cdn.jsdelivr.net/npm/remixicon@3.5.0/fonts/remixicon.css" rel="stylesheet">
</head>
<body style="margin:0;background:#f6f7fb;">
<div class="pm-report-wrap">
    <div class="pm-r-card">
        <div class="pm-r-cover">
            <div class="pm-r-cover-top">
                <div>
                    <div class="pm-r-code">RIASEC</div>
                    <div class="pm-r-role">${escapeHtml(title)}</div>
                    <div class="pm-r-sub">报告对象：${escapeHtml(nameText)} · 脱敏=${mask ? '开' : '关'} · 含榜单=${includeRanking ? '开' : '关'}</div>
                </div>
                <div style="font-size:12px;color:rgba(17,17,17,.58);">报告预览</div>
            </div>
        </div>
        <div class="pm-r-section">
            ${showSummary ? `
                <div class="pm-r-wide">
                    <div class="t">总体概览</div>
                    <div class="d">你的兴趣组合倾向为 ${escapeHtml(top.join(' / '))}，建议优先选择与“动手实践/服务支持/组织协调”相关的学习与岗位探索路径。</div>
                </div>
            ` : ``}
            ${showRiasec ? `
                <div class="pm-r-wide">
                    <div class="t">RIASEC 解读</div>
                    <div class="d">R：偏好动手与工具；S：偏好助人与沟通；E：偏好组织与影响他人。建议结合课程项目进行验证。</div>
                </div>
            ` : ``}
            ${includeRanking ? `
                <div class="pm-r-warn">隐私提示：含榜单已开启，脱敏将被强制开启。</div>
            ` : ``}
        </div>
    </div>
</div>
</body>
</html>`;
    };

    let lastPreviewHtml = '';

    const buildPreviewHtml = (it) => {
        if (String(it?.type || '') === 'personality') return buildPersonalityReportPreviewHtml(it);
        return buildJobReportPreviewHtml(it);
    };

    const loadReleaseState = () => {
        try {
            const raw = sessionStorage.getItem('mcAssessmentReleaseState');
            if (!raw) return {};
            const parsed = JSON.parse(raw);
            return parsed && typeof parsed === 'object' ? parsed : {};
        } catch {
            return {};
        }
    };
    const saveReleaseState = (state) => {
        try { sessionStorage.setItem('mcAssessmentReleaseState', JSON.stringify(state || {})); } catch { }
    };
    const setStudentRelease = (testType, testId, patch) => {
        const key = `${String(testType)}:${String(testId)}`;
        const state = loadReleaseState();
        const prev = state[key] || {};
        state[key] = { ...prev, ...(patch || {}) };
        saveReleaseState(state);
    };

    const loadStore = () => {
        try {
            const raw = sessionStorage.getItem('rcDemoReports');
            if (!raw) return null;
            const parsed = JSON.parse(raw);
            return Array.isArray(parsed) ? parsed : null;
        } catch {
            return null;
        }
    };
    const saveStore = (items) => {
        try { sessionStorage.setItem('rcDemoReports', JSON.stringify(items || [])); } catch { }
    };

    const demoRecipients = [
        { id: 'stu-001', name: '张三', className: '计应2301' },
        { id: 'stu-002', name: '李四', className: '计应2301' },
        { id: 'stu-003', name: '王五', className: '计应2302' },
        { id: 'stu-004', name: '赵六', className: '计应2302' }
    ];

    const makeDefault = () => ([
        {
            id: 'rc-001',
            name: '岗位技能测评综合报告（示例）',
            type: 'job',
            status: 'unissued',
            createdAt: fmtNow(),
            templateId: 'tpl-job-1',
            modules: [
                { key: 'summary', name: '总体概览', enabled: true },
                { key: 'ability', name: '能力画像', enabled: true },
                { key: 'ranking', name: '榜单', enabled: false }
            ],
            privacy: { includeRanking: false, mask: true },
            mergePolicy: 'last',
            selectedAssessmentIds: ['am-001'],
            orgScope: { type: 'class', value: '计应2301' },
            targets: [{ testType: 'job', testId: 'demo-model-completed' }],
            recipients: []
        },
        {
            id: 'rc-002',
            name: '性格测评报告（已发放）',
            type: 'personality',
            status: 'issued',
            createdAt: fmtNow(),
            templateId: 'tpl-personality-1',
            modules: [
                { key: 'summary', name: '总体概览', enabled: true },
                { key: 'riasec', name: 'RIASEC 解读', enabled: true }
            ],
            privacy: { includeRanking: false, mask: true },
            mergePolicy: 'last',
            selectedAssessmentIds: ['am-002'],
            orgScope: { type: 'class', value: '计应2302' },
            targets: [{ testType: 'personality', testId: 'personality-001' }],
            recipients: demoRecipients.slice(0, 2).map(x => x.id)
        },
        {
            id: 'rc-003',
            name: '常规测评报告（生成失败）',
            type: 'regular',
            status: 'failed',
            createdAt: fmtNow(),
            templateId: 'tpl-regular-1',
            modules: [{ key: 'summary', name: '总体概览', enabled: true }],
            privacy: { includeRanking: false, mask: true },
            mergePolicy: 'avg',
            selectedAssessmentIds: ['am-003'],
            orgScope: { type: 'grade', value: '2023级' },
            targets: [{ testType: 'job', testId: 'demo-model-ended' }],
            recipients: []
        }
    ]);

    let items = loadStore();
    if (!items) {
        items = makeDefault();
        saveStore(items);
    }
    let activeId = '';
    let wizard = null;
    let issueSelected = new Set();

    const persist = () => saveStore(items);
    const getItemById = (id) => items.find(x => String(x.id) === String(id)) || null;

    const renderList = () => {
        const q = String(searchInput.value || '').trim();
        const st = statusFilter.value || 'all';
        const filtered = (items || []).filter(it => {
            if (q && !String(it.name || '').includes(q)) return false;
            if (st !== 'all' && String(it.status) !== st) return false;
            return true;
        });
        tableBody.innerHTML = filtered.map(it => {
            const canIssue = it.status === 'unissued';
            const canRecords = it.status === 'issued';
            const canRetry = it.status === 'failed';
            const issueTitle = canIssue ? '' : '仅未发放可发放';
            const recTitle = canRecords ? '' : '仅已发放可查看';
            const retryTitle = canRetry ? '' : '仅生成失败可重试';
            const statusBadge = `<span class="rc-status-badge st-${String(it.status || 'unissued')}">${statusLabel(it.status)}</span>`;
            return `
                <tr data-rc-id="${String(it.id)}">
                    <td>${String(it.name || '')}</td>
                    <td>${typeLabel(it.type)}</td>
                    <td>${statusBadge}</td>
                    <td>${String(it.createdAt || '')}</td>
                    <td>
                        <button class="btn btn-outline btn-sm" type="button" data-rc-action="detail">查看</button>
                        <button class="btn btn-primary btn-sm" type="button" data-rc-action="issue" ${canIssue ? '' : 'disabled'} title="${issueTitle}">发放</button>
                        <button class="btn btn-outline btn-sm" type="button" data-rc-action="records" ${canRecords ? '' : 'disabled'} title="${recTitle}">分发记录</button>
                        <button class="btn btn-outline btn-sm" type="button" data-rc-action="retry" ${canRetry ? '' : 'disabled'} title="${retryTitle}">重试</button>
                    </td>
                </tr>
            `;
        }).join('');
    };

    const showList = () => {
        listPanel.classList.remove('hidden');
        detailPanel.classList.add('hidden');
        activeId = '';
        renderList();
    };

    const setBtnEnabled = (btn, enabled, title) => {
        if (!btn) return;
        btn.disabled = !enabled;
        btn.title = enabled ? '' : (title || '');
    };

    const renderDetail = (it) => {
        if (!it) return;
        if (detailTitle) detailTitle.textContent = `报告详情/预览 · ${String(it.name || '')}`;
        if (detailMeta) detailMeta.textContent = `${typeLabel(it.type)} · ${statusLabel(it.status)} · 创建时间 ${String(it.createdAt || '')}`;
        setBtnEnabled(detailIssue, it.status === 'unissued', '仅未发放可发放');
        setBtnEnabled(detailDownload, it.status !== 'failed', '生成失败不可下载');
        setBtnEnabled(detailRecords, it.status === 'issued', '仅已发放可查看分发记录');
        if (previewBox) {
            lastPreviewHtml = buildPreviewHtml(it);
            previewBox.innerHTML = '';
            const iframe = document.createElement('iframe');
            iframe.title = '报告预览';
            iframe.style.width = '100%';
            iframe.style.height = '72vh';
            iframe.style.border = '1px solid rgba(0,0,0,0.08)';
            iframe.style.borderRadius = '14px';
            iframe.style.background = '#fff';
            iframe.setAttribute('sandbox', 'allow-same-origin');
            iframe.srcdoc = lastPreviewHtml;
            previewBox.appendChild(iframe);
        }
    };

    const showDetail = (id) => {
        const it = getItemById(id);
        if (!it) return;
        activeId = it.id;
        listPanel.classList.add('hidden');
        detailPanel.classList.remove('hidden');
        renderDetail(it);
    };

    const openWizard = () => {
        wizard = {
            step: 1,
            type: '',
            templateId: '',
            modules: [],
            privacy: { includeRanking: false, mask: true },
            selectedAssessmentIds: new Set(),
            mergePolicy: 'last',
            orgScopeType: 'class',
            orgScopeValue: '',
            name: ''
        };
        wizardModal.classList.remove('hidden');
        renderWizard();
    };

    const closeWizard = () => {
        wizardModal.classList.add('hidden');
        wizard = null;
    };

    const renderWizard = () => {
        if (!wizard) return;
        const s = wizard.step;
        wizardStepTabs.forEach(b => b.classList.toggle('active', b.getAttribute('data-rc-step') === String(s)));
        wizardStepPanels.forEach((el, k) => el && el.classList.toggle('hidden', k !== s));
        wizardPrev.disabled = s <= 1;
        wizardNext.textContent = s >= 6 ? '生成报告' : '下一步';

        const step1 = wizardStepPanels.get(1);
        if (step1) {
            step1.innerHTML = `
                <div class="form-group">
                    <label>选择报告类型 <span class="required">*</span></label>
                    <div class="radio-group">
                        <label class="radio-label"><input type="radio" name="rc-type" value="job" ${wizard.type === 'job' ? 'checked' : ''}> 岗位类</label>
                        <label class="radio-label"><input type="radio" name="rc-type" value="regular" ${wizard.type === 'regular' ? 'checked' : ''}> 常规</label>
                        <label class="radio-label"><input type="radio" name="rc-type" value="personality" ${wizard.type === 'personality' ? 'checked' : ''}> 性格</label>
                    </div>
                </div>
                <div class="form-group">
                    <label>报告名称 <span class="required">*</span></label>
                    <input type="text" class="form-input" id="rc-name-input" value="${String(wizard.name || '')}" placeholder="请输入报告名称">
                </div>
            `;
        }
        const step2 = wizardStepPanels.get(2);
        if (step2) {
            const options = [
                { id: 'tpl-job-1', name: '岗位类模板（内置）' },
                { id: 'tpl-personality-1', name: '性格类模板（内置）' },
                { id: 'tpl-regular-1', name: '常规模板（内置）' }
            ].filter(x => !wizard.type || (wizard.type === 'job' ? x.id.startsWith('tpl-job') : wizard.type === 'personality' ? x.id.startsWith('tpl-personality') : x.id.startsWith('tpl-regular')));
            step2.innerHTML = `
                <div class="form-group">
                    <label>选择模板 <span class="required">*</span></label>
                    <select class="form-select" id="rc-template-select">
                        <option value="">请选择</option>
                        ${options.map(o => `<option value="${o.id}" ${wizard.templateId === o.id ? 'selected' : ''}>${o.name}</option>`).join('')}
                    </select>
                </div>
            `;
        }
        const step3 = wizardStepPanels.get(3);
        if (step3) {
            if (!wizard.modules.length) {
                const base = wizard.type === 'personality'
                    ? [{ key: 'summary', name: '总体概览' }, { key: 'riasec', name: 'RIASEC 解读' }]
                    : [{ key: 'summary', name: '总体概览' }, { key: 'ability', name: '能力画像' }, { key: 'ranking', name: '榜单' }];
                wizard.modules = base.map((m, idx) => ({ ...m, enabled: idx < 2 }));
                wizard.privacy.includeRanking = false;
                wizard.privacy.mask = true;
            }
            step3.innerHTML = `
                <div class="paper-card" style="margin-bottom:12px;">
                    <div class="paper-card-title">模板配置（P0粒度）</div>
                    <div class="paper-card-content" style="padding:14px;">
                        <div style="display:grid;gap:10px;">
                            ${(wizard.modules || []).map((m, i) => `
                                <div style="display:flex;align-items:center;gap:10px;flex-wrap:wrap;border:1px solid var(--border-color);border-radius:12px;padding:10px;">
                                    <label class="checkbox-label" style="display:flex;align-items:center;gap:8px;margin:0;">
                                        <input type="checkbox" data-rc-module="${m.key}" ${m.enabled ? 'checked' : ''}>
                                        <span>${m.name}</span>
                                    </label>
                                    <div style="margin-left:auto;display:flex;gap:8px;">
                                        <button class="btn btn-outline btn-sm" type="button" data-rc-move="up" data-rc-key="${m.key}" ${i === 0 ? 'disabled' : ''}>上移</button>
                                        <button class="btn btn-outline btn-sm" type="button" data-rc-move="down" data-rc-key="${m.key}" ${i === wizard.modules.length - 1 ? 'disabled' : ''}>下移</button>
                                    </div>
                                </div>
                            `).join('')}
                        </div>
                    </div>
                </div>
                <div class="paper-card">
                    <div class="paper-card-title">隐私开关</div>
                    <div class="paper-card-content" style="padding:14px;display:grid;gap:10px;">
                        <label class="checkbox-label" style="display:flex;align-items:center;gap:8px;">
                            <input type="checkbox" id="rc-privacy-mask" ${wizard.privacy.mask ? 'checked' : ''} ${wizard.privacy.includeRanking ? 'disabled' : ''}>
                            <span>脱敏（默认开）</span>
                        </label>
                        <label class="checkbox-label" style="display:flex;align-items:center;gap:8px;">
                            <input type="checkbox" id="rc-privacy-ranking" ${wizard.privacy.includeRanking ? 'checked' : ''}>
                            <span>是否含个人榜单（默认关）</span>
                        </label>
                    </div>
                </div>
            `;
        }
        const step4 = wizardStepPanels.get(4);
        if (step4) {
            const options = [
                { id: 'am-001', name: '岗位技能测评-数据分析（示例）' },
                { id: 'am-002', name: '性格测评（示例）' },
                { id: 'am-004', name: '岗位技能测评-网络安全（示例）' }
            ];
            const selectedCount = wizard.selectedAssessmentIds.size;
            step4.innerHTML = `
                <div style="display:flex;gap:10px;flex-wrap:wrap;margin-bottom:10px;">
                    <span class="total-info">已选 ${selectedCount} 个测评项目</span>
                </div>
                <div style="display:grid;gap:8px;margin-bottom:12px;">
                    ${options.map(o => `
                        <label class="checkbox-label" style="display:flex;align-items:center;gap:8px;">
                            <input type="checkbox" data-rc-assess="${o.id}" ${wizard.selectedAssessmentIds.has(o.id) ? 'checked' : ''}>
                            <span>${o.name}</span>
                        </label>
                    `).join('')}
                </div>
                <div class="form-group">
                    <label>合并口径</label>
                    <select class="form-select" id="rc-merge-policy">
                        <option value="last" ${wizard.mergePolicy === 'last' ? 'selected' : ''}>最近一次</option>
                        <option value="best" ${wizard.mergePolicy === 'best' ? 'selected' : ''}>最高分</option>
                        <option value="avg" ${wizard.mergePolicy === 'avg' ? 'selected' : ''}>平均分</option>
                    </select>
                </div>
            `;
        }
        const step5 = wizardStepPanels.get(5);
        if (step5) {
            step5.innerHTML = `
                <div class="form-group">
                    <label>组织范围 <span class="required">*</span></label>
                    <select class="form-select" id="rc-org-type">
                        <option value="class" ${wizard.orgScopeType === 'class' ? 'selected' : ''}>班级</option>
                        <option value="grade" ${wizard.orgScopeType === 'grade' ? 'selected' : ''}>年级</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>范围值 <span class="required">*</span></label>
                    <input type="text" class="form-input" id="rc-org-value" value="${String(wizard.orgScopeValue || '')}" placeholder="例如：计应2301 / 2023级">
                </div>
            `;
        }
        const step6 = wizardStepPanels.get(6);
        if (step6) {
            const modules = (wizard.modules || []).map(m => `${m.enabled ? '启用' : '关闭'} · ${m.name}`).join('；');
            step6.innerHTML = `
                <div class="paper-card">
                    <div class="paper-card-title">确认生成（手动生成）</div>
                    <div class="paper-card-content" style="padding:14px;line-height:1.8;">
                        <div>报告名称：${String(wizard.name || '未填写')}</div>
                        <div>类型：${typeLabel(wizard.type || '')}</div>
                        <div>模板：${String(wizard.templateId || '未选择')}</div>
                        <div>模块：${modules || '--'}</div>
                        <div>隐私：脱敏=${wizard.privacy.mask ? '开' : '关'}；含榜单=${wizard.privacy.includeRanking ? '开' : '关'}</div>
                        <div>测评项目：${Array.from(wizard.selectedAssessmentIds).join(', ') || '未选择'}</div>
                        <div>合并口径：${String(wizard.mergePolicy || '--')}</div>
                        <div>组织范围：${String(wizard.orgScopeType || '--')} / ${String(wizard.orgScopeValue || '--')}</div>
                    </div>
                </div>
            `;
        }

        wizardNext.disabled = !validateWizardStep(s);
    };

    const validateWizardStep = (step) => {
        if (!wizard) return false;
        if (step === 1) return !!wizard.type && !!String(wizard.name || '').trim();
        if (step === 2) return !!wizard.templateId;
        if (step === 3) return true;
        if (step === 4) return wizard.selectedAssessmentIds.size > 0;
        if (step === 5) return !!String(wizard.orgScopeValue || '').trim();
        if (step === 6) return true;
        return true;
    };

    const moveWizardStep = (delta) => {
        if (!wizard) return;
        wizard.step = Math.max(1, Math.min(6, wizard.step + delta));
        renderWizard();
    };

    const createReportFromWizard = () => {
        if (!wizard) return null;
        const id = `rc-${Math.floor(Math.random() * 9000 + 1000)}`;
        const type = wizard.type || 'job';
        const report = {
            id,
            name: String(wizard.name || '').trim() || '未命名报告',
            type,
            status: 'unissued',
            createdAt: fmtNow(),
            templateId: wizard.templateId,
            modules: (wizard.modules || []).map(m => ({ key: m.key, name: m.name, enabled: !!m.enabled })),
            privacy: { includeRanking: !!wizard.privacy.includeRanking, mask: !!wizard.privacy.mask },
            mergePolicy: wizard.mergePolicy || 'last',
            selectedAssessmentIds: Array.from(wizard.selectedAssessmentIds),
            orgScope: { type: wizard.orgScopeType || 'class', value: wizard.orgScopeValue || '' },
            targets: (() => {
                if (type === 'personality') return [{ testType: 'personality', testId: 'personality-001' }];
                return [{ testType: 'job', testId: 'demo-model-completed' }];
            })(),
            recipients: []
        };
        items.unshift(report);
        persist();
        return report;
    };

    const openIssue = (it) => {
        if (!issueModal || !issueBody) return;
        issueSelected = new Set(it.recipients || []);
        const rows = demoRecipients.map(r => {
            const checked = issueSelected.has(r.id);
            return `
                <label class="checkbox-label" style="display:flex;align-items:center;gap:8px;">
                    <input type="checkbox" data-rc-recipient="${r.id}" ${checked ? 'checked' : ''}>
                    <span>${r.className} · ${r.name}</span>
                </label>
            `;
        }).join('');
        issueBody.innerHTML = `
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;">
                <label class="checkbox-label" style="display:flex;align-items:center;gap:8px;margin:0;">
                    <input type="checkbox" id="rc-recipient-all">
                    <span>全选</span>
                </label>
                <span class="total-info">已选 ${issueSelected.size} 人</span>
            </div>
            <div style="display:grid;gap:8px;margin-bottom:12px;">${rows}</div>
            <div class="paper-card">
                <div class="paper-card-title">隐私提示</div>
                <div class="paper-card-content" style="padding:14px;line-height:1.8;">
                    <div>脱敏：${it.privacy?.mask ? '开' : '关'}</div>
                    <div>是否含榜单：${it.privacy?.includeRanking ? '开' : '关'}</div>
                </div>
            </div>
        `;
        const all = issueBody.querySelector('#rc-recipient-all');
        if (all) all.checked = issueSelected.size === demoRecipients.length;
        issueModal.classList.remove('hidden');
    };

    const closeIssue = () => {
        issueModal?.classList.add('hidden');
        issueSelected = new Set();
    };

    const issueReport = (it) => {
        if (!it || it.status !== 'unissued') return;
        if (!issueSelected.size) return;
        it.status = 'issued';
        it.recipients = Array.from(issueSelected);
        (it.targets || []).forEach(t => {
            if (t?.testType && t?.testId) setStudentRelease(t.testType, t.testId, { reportIssued: true });
        });
        persist();
        renderList();
        renderDetail(it);
        closeIssue();
    };

    view.addEventListener('click', (e) => {
        const row = e.target.closest?.('tr[data-rc-id]');
        const actionBtn = e.target.closest?.('[data-rc-action]');
        if (row && actionBtn) {
            const id = row.getAttribute('data-rc-id');
            const action = actionBtn.getAttribute('data-rc-action');
            const it = getItemById(id);
            if (!it) return;
            if (action === 'detail') showDetail(id);
            if (action === 'issue') {
                showDetail(id);
                openIssue(it);
            }
            if (action === 'records') showToast('分发记录（原型占位）');
            if (action === 'retry') {
                if (it.status !== 'failed') return;
                it.status = 'unissued';
                persist();
                renderList();
            }
            return;
        }
        const moveBtn = e.target.closest?.('[data-rc-move]');
        if (wizard && moveBtn) {
            const dir = moveBtn.getAttribute('data-rc-move');
            const key = moveBtn.getAttribute('data-rc-key');
            const idx = (wizard.modules || []).findIndex(m => m.key === key);
            if (idx >= 0) {
                const next = dir === 'up' ? idx - 1 : idx + 1;
                if (next >= 0 && next < wizard.modules.length) {
                    const tmp = wizard.modules[idx];
                    wizard.modules[idx] = wizard.modules[next];
                    wizard.modules[next] = tmp;
                    renderWizard();
                }
            }
            return;
        }
    });

    view.addEventListener('input', (e) => {
        if (!wizard) return;
        const t = e.target;
        if (!t) return;
        if (t.id === 'rc-name-input') wizard.name = t.value || '';
        if (t.id === 'rc-org-value') wizard.orgScopeValue = t.value || '';
        renderWizard();
    });

    view.addEventListener('change', (e) => {
        const t = e.target;
        if (!t) return;
        if (wizard) {
            if (t.name === 'rc-type') {
                wizard.type = t.value || '';
                wizard.templateId = '';
                wizard.modules = [];
            }
            if (t.id === 'rc-template-select') wizard.templateId = t.value || '';
            if (t.hasAttribute('data-rc-module')) {
                const key = t.getAttribute('data-rc-module');
                const m = (wizard.modules || []).find(x => x.key === key);
                if (m) m.enabled = !!t.checked;
            }
            if (t.id === 'rc-privacy-mask') {
                if (wizard.privacy.includeRanking) wizard.privacy.mask = true;
                else wizard.privacy.mask = !!t.checked;
            }
            if (t.id === 'rc-privacy-ranking') {
                wizard.privacy.includeRanking = !!t.checked;
                if (wizard.privacy.includeRanking) wizard.privacy.mask = true;
            }
            if (t.hasAttribute('data-rc-assess')) {
                const aid = t.getAttribute('data-rc-assess');
                if (t.checked) wizard.selectedAssessmentIds.add(aid);
                else wizard.selectedAssessmentIds.delete(aid);
            }
            if (t.id === 'rc-merge-policy') wizard.mergePolicy = t.value || 'last';
            if (t.id === 'rc-org-type') wizard.orgScopeType = t.value || 'class';
            renderWizard();
        }
        if (t.id === 'rc-filter-status') renderList();
    });

    createBtn.addEventListener('click', () => openWizard());
    wizardClose?.addEventListener('click', () => closeWizard());
    wizardModal.addEventListener('click', (e) => { if (e.target === wizardModal) closeWizard(); });
    wizardPrev.addEventListener('click', () => moveWizardStep(-1));
    wizardNext.addEventListener('click', () => {
        if (!wizard) return;
        if (!validateWizardStep(wizard.step)) return;
        if (wizard.step >= 6) {
            const report = createReportFromWizard();
            closeWizard();
            renderList();
            if (report) showDetail(report.id);
            return;
        }
        moveWizardStep(1);
    });

    issueClose?.addEventListener('click', () => closeIssue());
    issueCancel?.addEventListener('click', () => closeIssue());
    issueModal?.addEventListener('click', (e) => { if (e.target === issueModal) closeIssue(); });
    issueModal?.addEventListener('change', (e) => {
        const t = e.target;
        if (!t) return;
        if (t.id === 'rc-recipient-all') {
            if (t.checked) issueSelected = new Set(demoRecipients.map(r => r.id));
            else issueSelected = new Set();
            const it = getItemById(activeId);
            if (it) openIssue(it);
            return;
        }
        if (!t.hasAttribute('data-rc-recipient')) return;
        const rid = t.getAttribute('data-rc-recipient');
        if (t.checked) issueSelected.add(rid);
        else issueSelected.delete(rid);
        const it = getItemById(activeId);
        if (it) openIssue(it);
    });
    issueConfirm?.addEventListener('click', () => {
        const it = getItemById(activeId);
        if (!it) return;
        issueReport(it);
    });

    detailBack?.addEventListener('click', () => showList());
    detailIssue?.addEventListener('click', () => {
        const it = getItemById(activeId);
        if (!it) return;
        if (it.status !== 'unissued') return;
        openIssue(it);
    });
    detailDownload?.addEventListener('click', () => {
        const it = getItemById(activeId);
        if (!it) return;
        if (it.status === 'failed') return;
        const html = lastPreviewHtml || buildPreviewHtml(it);
        if (!html) return;
        try {
            const blob = new Blob([html], { type: 'text/html;charset=utf-8' });
            const url = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `${String(it.name || '报告')}-预览.html`.replace(/[\\\/:*?"<>|]/g, '_');
            document.body.appendChild(a);
            a.click();
            a.remove();
            setTimeout(() => URL.revokeObjectURL(url), 1000);
        } catch {
        }
    });
    detailRecords?.addEventListener('click', () => showToast('分发记录（原型占位）'));

    searchBtn?.addEventListener('click', () => renderList());
    searchInput.addEventListener('keydown', (e) => { if (e.key === 'Enter') renderList(); });
    resetBtn.addEventListener('click', () => {
        statusFilter.value = 'all';
        searchInput.value = '';
        renderList();
    });

    showList();
}

function initPaperManagement() {
    // 试卷库已升级为“分组/目录/筛选统一”（阶段 2）：优先使用独立模块，保留旧实现作为兜底
    if (window.PaperManagement && typeof window.PaperManagement.init === 'function') {
        window.PaperManagement.init();
        return;
    }
    const view = document.getElementById('view-paper-management');
    if (!view) return;

    const defaultData = [
        {
            id: 'paper-001',
            name: 'AI 生成试卷 - 软件工程师',
            paperType: 'evaluation',
            status: '未发布',
            model: '软件工程师岗位模型 (v1.0)',
            totalScore: 100,
            createdAt: '2026-03-03 10:30'
        },
        {
            id: 'paper-004',
            name: '职业素养测评卷 A',
            paperType: 'evaluation',
            status: '未发布',
            model: '公共基础岗位模型 (v1.0)',
            totalScore: 100,
            createdAt: '2026-03-11 14:20'
        },
        {
            id: 'paper-005',
            name: '期中测评卷 - Web 前端',
            paperType: 'evaluation',
            status: '未发布',
            model: 'Web 前端开发岗位模型 (v1.1)',
            totalScore: 100,
            createdAt: '2026-03-11 09:35'
        },
        {
            id: 'paper-002',
            name: '期末测评卷',
            paperType: 'evaluation',
            status: '已发布',
            model: '数据分析师岗位模型 (v2.0)',
            totalScore: 120,
            createdAt: '2026-03-02 16:20'
        },
        {
            id: 'paper-006',
            name: '综合能力测评卷 B',
            paperType: 'evaluation',
            status: '已发布',
            model: '网络安全运维岗位模型 (v1.0)',
            totalScore: 90,
            createdAt: '2026-03-10 18:05'
        },
        {
            id: 'paper-007',
            name: '专项训练卷 - Python 基础',
            paperType: 'normal',
            status: '已发布',
            model: '—',
            totalScore: 80,
            createdAt: '2026-03-11 17:40'
        },
        {
            id: 'paper-003',
            name: '综合能力评估卷',
            paperType: 'evaluation',
            status: '已发布',
            model: '汽车维修岗位模型 (v1.0)',
            totalScore: 80,
            createdAt: '2026-02-28 09:10'
        },
        {
            id: 'paper-008',
            name: '实训结课测评卷',
            paperType: 'evaluation',
            status: '已发布',
            model: '电子商务运营岗位模型 (v1.0)',
            totalScore: 100,
            createdAt: '2026-02-27 10:10'
        },
        {
            id: 'paper-009',
            name: '岗位胜任力评估卷',
            paperType: 'evaluation',
            status: '已发布',
            model: '会计实务岗位模型 (v1.0)',
            totalScore: 120,
            createdAt: '2026-02-24 11:30'
        }
    ];
    let data = defaultData.slice();
    let backendListLoaded = false;

    const pad2 = (n) => String(n).padStart(2, '0');
    const fmtNow = () => {
        const d = new Date();
        const yyyy = d.getFullYear();
        const mm = pad2(d.getMonth() + 1);
        const dd = pad2(d.getDate());
        const hh = pad2(d.getHours());
        const mi = pad2(d.getMinutes());
        return `${yyyy}-${mm}-${dd} ${hh}:${mi}`;
    };

    const loadPaperLibraryStore = () => {
        try {
            const raw = sessionStorage.getItem('paperLibraryPapers');
            if (!raw) return [];
            const parsed = JSON.parse(raw);
            return Array.isArray(parsed) ? parsed : [];
        } catch {
            return [];
        }
    };

    const persistPaperLibraryStore = (items) => {
        try {
            sessionStorage.setItem('paperLibraryPapers', JSON.stringify(items || []));
        } catch {
        }
    };

    // 试卷库列表优先从后端获取（可验收：刷新页面仍可看到试卷）
    // - 兼容 file:// 打开原型页面（此时显式请求 http://localhost:8080）
    // - 后端不可用时，降级使用原有的演示数据 + sessionStorage 缓存
    const API_BASE = (location.protocol === 'file:' || location.origin === 'null') ? 'http://localhost:8080' : '';
    const API_CREDENTIALS = API_BASE ? 'omit' : 'include';
    const apiRequest = async (url, options) => {
        const tokenName = String(sessionStorage.getItem('tokenName') || 'satoken').trim() || 'satoken';
        const tokenValue = String(sessionStorage.getItem('tokenValue') || '').trim();
        const headers = { 'Content-Type': 'application/json' };
        if (tokenValue) headers[tokenName] = tokenValue;
        const res = await fetch(`${API_BASE}${url}`, {
            method: 'GET',
            credentials: API_CREDENTIALS,
            headers,
            ...(options || {})
        });
        const text = await res.text();
        let json;
        try { json = JSON.parse(text); } catch { json = null; }
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        if (json && typeof json === 'object' && Object.prototype.hasOwnProperty.call(json, 'code')) {
            if (json.code === 40100) {
                const u = `login.html?returnUrl=${encodeURIComponent(location.href)}`;
                window.location.replace(u);
                throw new Error('未登录');
            }
            if (json.code !== 0) throw new Error(String(json.message || '请求失败'));
            return json.data;
        }
        return json;
    };

    const hydratePaperLibraryStoreFromBackend = async () => {
        try {
            const list = await apiRequest('/api/papers');
            if (!Array.isArray(list)) return;
            const mapped = list.map(p => ({
                id: String(p?.id || ''),
                name: String(p?.name || '').trim() || '未命名试卷',
                paperType: String(p?.type || '') === 'evaluation' ? 'evaluation' : 'normal',
                status: String(p?.status || '') === 'published' ? '已发布' : '未发布',
                model: '—',
                totalScore: Number(p?.totalScore || 0) || 0,
                createdAt: String(p?.createdAt || '').trim() || fmtNow()
            })).filter(x => x.id);
            if (!mapped.length) return;
            persistPaperLibraryStore(mapped);
            backendListLoaded = true;
        } catch {
        }
    };

    const loadPaperLibraryPaperMap = () => {
        try {
            const raw = sessionStorage.getItem('paperLibraryPaperMap');
            if (!raw) return {};
            const parsed = JSON.parse(raw);
            return parsed && typeof parsed === 'object' ? parsed : {};
        } catch {
            return {};
        }
    };

    const persistPaperLibraryPaperMap = (map) => {
        try {
            sessionStorage.setItem('paperLibraryPaperMap', JSON.stringify(map || {}));
        } catch {
        }
    };

    const computeTotalScoreFromPaper = (paper) => {
        try {
            const p = paper;
            if (!p || !Array.isArray(p.questions)) return 0;
            const scorable = [];
            p.questions.forEach(q => {
                if (q?.type === 'material') {
                    (Array.isArray(q.subQuestions) ? q.subQuestions : []).forEach(sq => scorable.push(sq));
                    return;
                }
                scorable.push(q);
            });
            const total = scorable.reduce((s, q) => s + (Number(q?.score) || 0), 0);
            return Math.round(total * 10) / 10;
        } catch {
            return 0;
        }
    };

    const hasAiQuestions = (paper) => {
        try {
            const p = paper;
            if (!p || !Array.isArray(p.questions)) return false;
            for (const q of p.questions) {
                if (!q) continue;
                if (q.source === 'ai') return true;
                if (q.type === 'material') {
                    const subs = Array.isArray(q.subQuestions) ? q.subQuestions : [];
                    if (subs.some(sq => sq && sq.source === 'ai')) return true;
                }
            }
            return false;
        } catch {
            return false;
        }
    };

    const paperToListItem = (paper, existing) => {
        const p = paper || {};
        const createdAt = existing?.createdAt || fmtNow();
        const status = p.status === 'published' ? '已发布' : '未发布';
        const model = String(p.modelLabel || p.modelName || p.modelId || existing?.model || '').trim() || '—';
        const paperType = p.type === 'evaluation' ? 'evaluation' : 'normal';
        return {
            id: String(p.id || existing?.id || ''),
            name: String(p.name || existing?.name || '').trim() || '未命名试卷',
            status,
            paperType,
            model,
            totalScore: computeTotalScoreFromPaper(p),
            createdAt
        };
    };

    const mergePaperLibraryStoreIntoData = () => {
        const stored = loadPaperLibraryStore();
        if (backendListLoaded) {
            data = Array.isArray(stored) ? stored.slice() : [];
            return;
        }
        const storedIds = new Set(stored.map(x => String(x?.id || '')).filter(Boolean));
        data = stored.concat(defaultData.filter(x => !storedIds.has(String(x.id))));
    };
    mergePaperLibraryStoreIntoData();

    const ensurePaperMapHasDefaults = () => {
        try {
            const map = loadPaperLibraryPaperMap();
            let changed = false;
            defaultData.forEach(it => {
                const id = String(it?.id || '');
                if (!id) return;
                if (map[id]) return;
                const type = it.paperType === 'evaluation' ? 'evaluation' : 'normal';
                map[id] = {
                    id,
                    type,
                    name: it.name || '',
                    modelId: type === 'evaluation' ? String(it.model || '') : '',
                    modelLabel: type === 'evaluation' ? String(it.model || '') : '',
                    status: it.status === '已发布' ? 'published' : 'draft',
                    typeOrder: ['single', 'multi', 'judge', 'blank', 'essay', 'material'],
                    questions: [],
                    scoring: {
                        mode: 'by_type',
                        byType: { single: 2, multi: 2, judge: 1, blank: 2, essay: 5 },
                        targetTotal: ''
                    }
                };
                changed = true;
            });
            if (changed) persistPaperLibraryPaperMap(map);
        } catch {
        }
    };
    ensurePaperMapHasDefaults();

    const body = document.getElementById('paper-list-body');
    const listPanel = document.getElementById('paper-list-panel');
    const detailPanel = document.getElementById('paper-detail-panel');
    const detailTitle = document.getElementById('paper-detail-title');
    const detailMeta = document.getElementById('paper-detail-meta');
    const editPanel = document.getElementById('paper-edit-panel');
    const editTitle = document.getElementById('paper-edit-title');
    const editSubtitle = document.getElementById('paper-edit-subtitle');
    const editName = document.getElementById('paper-edit-name');
    const editModel = document.getElementById('paper-edit-model');
    const editScore = document.getElementById('paper-edit-score');
    const editDuration = document.getElementById('paper-edit-duration');
    const editDistribution = document.getElementById('paper-edit-distribution');
    const editDifficulty = document.getElementById('paper-edit-difficulty');
    const editMode = document.getElementById('paper-edit-mode');
    const editStatus = document.getElementById('paper-edit-status');
    const editCreated = document.getElementById('paper-edit-created');
    const searchInput = document.getElementById('paper-search-input');
    const statusFilter = document.getElementById('paper-status-filter');
    const typeFilter = document.getElementById('paper-type-filter');
    const createdSortTh = document.getElementById('paper-created-sort-th');
    const modeFilter = document.getElementById('paper-mode-filter');
    const aiConfigModal = document.getElementById('paper-ai-config-modal');
    const aiLoading = document.getElementById('paper-ai-loading');
    const aiModelSelect = document.getElementById('paper-ai-model-select');
    const aiNameInput = document.getElementById('paper-ai-name');
    const aiTotalScoreInput = document.getElementById('paper-ai-total-score');

    const manualConfigModal = document.getElementById('paper-manual-config-modal');
    const manualModelSelect = document.getElementById('paper-manual-model-select');
    const manualNameInput = document.getElementById('paper-manual-name');
    const manualTotalScoreInput = document.getElementById('paper-manual-total-score');

    const aiQuestionList = document.getElementById('paper-ai-question-list');
    const aiCurrentTitle = document.getElementById('paper-ai-current-title');
    const aiStem = document.getElementById('paper-ai-stem');
    const aiAnswer = document.getElementById('paper-ai-answer');
    const aiExplain = document.getElementById('paper-ai-explain');
    const aiAbilities = document.getElementById('paper-ai-abilities');
    const aiScoreInput = document.getElementById('paper-ai-score');
    const aiOptionsSection = document.getElementById('paper-ai-options-section');
    const aiOptionsContainer = document.getElementById('paper-ai-options-container');

    let aiQuestions = [];
    let currentQuestionIndex = -1;
    let detailExpanded = false;

    const typeLabels = {
        single: '单选题',
        multi: '多选题',
        judge: '判断题',
        blank: '填空题',
        essay: '问答题',
        material: '材料题'
    };

    const formatMeta = (item) => {
        return `${item.status} · ${item.paperType === 'evaluation' ? '测评试卷' : '常规试卷'} · ${item.model} · 总分 ${item.totalScore} · 创建时间 ${item.createdAt}`;
    };

    const statusMap = {
        未发布: 'draft',
        已发布: 'published'
    };

    const parseDateTime = (s) => {
        if (!s) return null;
        const d = new Date(String(s));
        if (isNaN(d.getTime())) return null;
        return d;
    };

    const loadExamTimeConfig = (item) => {
        try {
            const raw = sessionStorage.getItem(`paperTimeConfig:${item.id}`);
            if (!raw) return;
            const cfg = JSON.parse(raw);
            if (cfg && (cfg.examStart || cfg.examEnd)) {
                item.examStart = cfg.examStart || '';
                item.examEnd = cfg.examEnd || '';
            }
        } catch {
        }
    };

    const computeStatusFromExamTime = (item) => {
        const start = parseDateTime(item.examStart);
        const end = parseDateTime(item.examEnd);
        if (!start && !end) return item.status;
        return item.status;
    };

    const formatExamTime = (item) => {
        const start = item.examStart || '';
        const end = item.examEnd || '';
        if (!start && !end) return '-';
        const fmt = (v) => String(v).replace('T', ' ');
        if (start && end) return `${fmt(start)} ~ ${fmt(end)}`;
        if (start) return `${fmt(start)} ~`;
        return `~ ${fmt(end)}`;
    };

    const refreshStatuses = () => {
        data.forEach(item => {
            loadExamTimeConfig(item);
            item.status = computeStatusFromExamTime(item);
        });
    };

    const ensureInviteModal = () => {
        let modal = document.getElementById('paper-invite-modal');
        if (modal) return modal;
        modal = document.createElement('div');
        modal.className = 'modal-overlay hidden';
        modal.id = 'paper-invite-modal';
        modal.innerHTML = `
            <div class="modal-container">
                <div class="modal-header">
                    <h3>测评邀请</h3>
                    <button class="btn-icon" data-close-paper-invite><i class="ri-close-line"></i></button>
                </div>
                <div class="modal-body">
                    <div style="display:flex; gap: 8px; margin-bottom: 12px;">
                        <button class="btn btn-outline btn-sm" data-paper-invite-mode="link">复制链接</button>
                        <button class="btn btn-outline btn-sm" data-paper-invite-mode="qr">生成二维码</button>
                    </div>
                    <div id="paper-invite-link-panel">
                        <div class="form-group" style="margin-bottom: 10px;">
                            <label>邀请链接</label>
                            <input type="text" class="form-input" id="paper-invite-link-input" readonly>
                        </div>
                        <button class="btn btn-primary btn-sm" data-paper-invite-copy-link>复制链接</button>
                    </div>
                    <div id="paper-invite-qr-panel" class="hidden">
                        <div style="display:flex; justify-content:center; padding: 8px 0 12px;">
                            <div id="paper-invite-qr-box" style="width: 220px; height: 220px; display:flex; align-items:center; justify-content:center; background: white; border: 1px solid var(--border-color); border-radius: var(--radius-md);"></div>
                        </div>
                        <div style="display:flex; justify-content:center; gap: 8px;">
                            <button class="btn btn-primary btn-sm" data-paper-invite-save-qr>保存二维码图片</button>
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-outline" data-close-paper-invite>关闭</button>
                </div>
            </div>
        `;
        view.appendChild(modal);
        return modal;
    };

    const buildInviteLink = (paperId) => {
        try {
            const url = new URL(window.location.href);
            url.hash = '';
            url.searchParams.set('entry', 'paper-invite');
            url.searchParams.set('paperId', paperId);
            return url.toString();
        } catch {
            return `paperId=${paperId}`;
        }
    };

    let inviteQrInstance = null;
    let inviteActivePaperId = '';

    const openInviteModal = (item) => {
        const modal = ensureInviteModal();
        inviteActivePaperId = item?.id || '';
        const link = buildInviteLink(inviteActivePaperId);
        const linkInput = modal.querySelector('#paper-invite-link-input');
        if (linkInput) linkInput.value = link;

        const linkPanel = modal.querySelector('#paper-invite-link-panel');
        const qrPanel = modal.querySelector('#paper-invite-qr-panel');
        linkPanel?.classList.remove('hidden');
        qrPanel?.classList.add('hidden');

        const qrBox = modal.querySelector('#paper-invite-qr-box');
        if (qrBox) {
            qrBox.innerHTML = '';
            if (inviteQrInstance && typeof inviteQrInstance.clear === 'function') {
                try { inviteQrInstance.clear(); } catch { }
            }
            try {
                inviteQrInstance = new QRCode(qrBox, {
                    text: link,
                    width: 220,
                    height: 220,
                    colorDark: '#000000',
                    colorLight: '#ffffff',
                    correctLevel: QRCode.CorrectLevel.H
                });
            } catch {
                inviteQrInstance = null;
            }
        }

        modal.classList.remove('hidden');
    };

    const ensureCopyNameModal = () => {
        let modal = document.getElementById('paper-copy-name-modal');
        if (modal) return modal;
        modal = document.createElement('div');
        modal.className = 'modal-overlay hidden';
        modal.id = 'paper-copy-name-modal';
        modal.innerHTML = `
            <div class="modal-container">
                <div class="modal-header">
                    <h3>复制试卷</h3>
                    <button class="btn-icon" type="button" data-close-paper-copy><i class="ri-close-line"></i></button>
                </div>
                <div class="modal-body">
                    <div class="form-group">
                        <label>试卷名称 <span class="required">*</span></label>
                        <input type="text" class="form-input" id="paper-copy-name-input" placeholder="请输入新试卷名称...">
                    </div>
                    <div class="paper-library-msg" id="paper-copy-name-msg"></div>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-outline" type="button" data-close-paper-copy>取消</button>
                    <button class="btn btn-primary" type="button" id="paper-copy-name-confirm">保存</button>
                </div>
            </div>
        `;
        view.appendChild(modal);
        Array.from(modal.querySelectorAll('[data-close-paper-copy]')).forEach(btn => btn.addEventListener('click', () => modal.classList.add('hidden')));
        modal.addEventListener('click', (e) => { if (e.target === modal) modal.classList.add('hidden'); });
        return modal;
    };

    let pendingCopyItem = null;

    const openCopyNameModal = (item) => {
        pendingCopyItem = item || null;
        const modal = ensureCopyNameModal();
        const msg = modal.querySelector('#paper-copy-name-msg');
        if (msg) msg.textContent = '';
        const input = modal.querySelector('#paper-copy-name-input');
        if (input) input.value = `${item?.name || ''} - 副本`;
        modal.classList.remove('hidden');
        setTimeout(() => input?.focus?.(), 0);
    };

    const closeInviteModal = () => {
        const modal = document.getElementById('paper-invite-modal');
        if (modal) modal.classList.add('hidden');
    };

    const copyText = async (text) => {
        if (!text) return false;
        if (navigator.clipboard && typeof navigator.clipboard.writeText === 'function') {
            try {
                await navigator.clipboard.writeText(text);
                return true;
            } catch {
            }
        }
        const ta = document.createElement('textarea');
        ta.value = text;
        ta.style.position = 'fixed';
        ta.style.opacity = '0';
        document.body.appendChild(ta);
        ta.focus();
        ta.select();
        let ok = false;
        try {
            ok = document.execCommand('copy');
        } catch {
        }
        document.body.removeChild(ta);
        return ok;
    };

    const saveQrFromModal = () => {
        const modal = document.getElementById('paper-invite-modal');
        if (!modal) return;
        const qrBox = modal.querySelector('#paper-invite-qr-box');
        if (!qrBox) return;
        const img = qrBox.querySelector('img');
        const canvas = qrBox.querySelector('canvas');
        let dataUrl = '';
        if (img && img.src && img.src.startsWith('data:image')) {
            dataUrl = img.src;
        } else if (canvas && typeof canvas.toDataURL === 'function') {
            try { dataUrl = canvas.toDataURL('image/png'); } catch { }
        }
        if (!dataUrl) return;
        const a = document.createElement('a');
        a.href = dataUrl;
        a.download = `测评邀请二维码-${inviteActivePaperId || 'paper'}.png`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
    };

    let createdSortDir = 'desc';
    const syncCreatedSortTh = () => {
        if (!createdSortTh) return;
        createdSortTh.setAttribute('data-sort-dir', createdSortDir);
        createdSortTh.querySelectorAll('[data-sort-icon]').forEach(i => {
            i.classList.toggle('active', i.getAttribute('data-sort-icon') === createdSortDir);
        });
    };
    syncCreatedSortTh();

    const ensureRefDetailModal = () => {
        let overlay = document.getElementById('cppt-ref-detail-modal');
        if (overlay) return overlay;
        overlay = document.createElement('div');
        overlay.className = 'modal-overlay hidden';
        overlay.id = 'cppt-ref-detail-modal';
        overlay.innerHTML = `
            <div class="modal-container large-modal">
                <div class="modal-header">
                    <h3 id="cppt-ref-detail-title">引用详情</h3>
                    <button class="btn-icon" type="button" data-close-ref-detail><i class="ri-close-line"></i></button>
                </div>
                <div class="modal-body" style="max-height:72vh;overflow:auto;">
                    <div id="cppt-ref-detail-body"></div>
                </div>
            </div>
        `;
        document.body.appendChild(overlay);
        overlay.addEventListener('click', (e) => {
            const close = e.target?.closest?.('[data-close-ref-detail]');
            if (close || e.target === overlay) overlay.classList.add('hidden');
        });
        return overlay;
    };

    const openRefDetailModal = (payload) => {
        const overlay = ensureRefDetailModal();
        const titleEl = overlay.querySelector('#cppt-ref-detail-title');
        const bodyEl = overlay.querySelector('#cppt-ref-detail-body');
        if (titleEl) titleEl.textContent = String(payload?.title || '引用详情');
        if (!bodyEl) return;
        const cols = Array.isArray(payload?.columns) ? payload.columns : [];
        const rows = Array.isArray(payload?.rows) ? payload.rows : [];
        const escapeHtml = (s) => String(s ?? '')
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
        const thead = `<tr>${cols.map(c => `<th>${escapeHtml(c.label || '')}</th>`).join('')}</tr>`;
        const tbody = rows.length
            ? rows.map(r => `<tr>${cols.map(c => `<td>${escapeHtml(r?.[String(c.key || '')] ?? '-')}</td>`).join('')}</tr>`).join('')
            : `<tr><td colspan="${cols.length}" style="padding:18px;color:rgba(17,17,17,.55);">暂无引用</td></tr>`;
        bodyEl.innerHTML = `
            <div class="table-container" style="box-shadow:none;padding:0;">
                <table class="data-table">
                    <thead>${thead}</thead>
                    <tbody>${tbody}</tbody>
                </table>
            </div>
        `;
        overlay.classList.remove('hidden');
    };

    const loadHomeworkItems = () => {
        try {
            const raw = sessionStorage.getItem('homeworkLibraryItems:v1');
            if (!raw) return [];
            const parsed = JSON.parse(raw);
            return Array.isArray(parsed) ? parsed : [];
        } catch {
            return [];
        }
    };

    const getPaperRefHomeworks = (paperId) => {
        const pid = String(paperId || '').trim();
        if (!pid) return [];
        return loadHomeworkItems().filter(it => String(it?.paperId || '').trim() === pid);
    };

    const renderList = () => {
        if (!body) return;
        mergePaperLibraryStoreIntoData();
        refreshStatuses();
        body.innerHTML = '';
        const keyword = (searchInput?.value || '').trim();
        const statusValue = statusFilter?.value || '';
        const typeValue = typeFilter?.value || '';
        const list = data.filter(item => {
            if (keyword && !item.name.includes(keyword)) return false;
            if (statusValue && statusMap[item.status] !== statusValue) return false;
            if (typeValue && String(item.paperType || '') !== String(typeValue)) return false;
            return true;
        }).sort((a, b) => {
            const parseCreated = (s) => {
                const raw = String(s || '').trim();
                if (!raw) return 0;
                if (/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}$/.test(raw)) {
                    const d = new Date(raw.replace(' ', 'T') + ':00');
                    return isNaN(d.getTime()) ? 0 : d.getTime();
                }
                const d = new Date(raw);
                return isNaN(d.getTime()) ? 0 : d.getTime();
            };
            const ta = parseCreated(a.createdAt);
            const tb = parseCreated(b.createdAt);
            const diff = ta - tb;
            return createdSortDir === 'asc' ? diff : -diff;
        });

        list.forEach(item => {
            const tr = document.createElement('tr');
            tr.dataset.id = item.id;
            const statusText = item.status === '已发布' ? '已发布' : '未发布';
            const canEdit = statusText === '未发布';
            const canDelete = statusText === '未发布';
            const hwRefs = getPaperRefHomeworks(item.id);
            const refCount = hwRefs.length;
            tr.innerHTML = `
                <td>${item.name}</td>
                <td>${statusText}</td>
                <td>${item.totalScore}</td>
                <td><button class="btn-icon" type="button" data-paper-refcount="${item.id}" title="查看引用详情" style="width:auto;padding:0 6px;min-width:0;color:var(--color-primary);font-weight:800;">${refCount}</button></td>
                <td>${item.createdAt}</td>
                <td>
                    <div class="paper-action-buttons">
                        <button class="paper-link-btn ${canEdit ? '' : 'disabled'}" data-paper-action="edit">编辑</button>
                        <button class="paper-link-btn" data-paper-action="copy">复制</button>
                        <button class="paper-link-btn" data-paper-action="detail">详情</button>
                        <button class="paper-link-btn danger ${canDelete ? '' : 'disabled'}" data-paper-action="delete">删除</button>
                    </div>
                </td>
            `;
            body.appendChild(tr);
        });
    };

    const showList = () => {
        listPanel?.classList.remove('hidden');
        detailPanel?.classList.add('hidden');
        editPanel?.classList.add('hidden');
        renderList();
    };

    const showEdit = (item, isCopy = false) => {
        if (!item) return;
        refreshStatuses();
        listPanel?.classList.add('hidden');
        detailPanel?.classList.add('hidden');
        editPanel?.classList.remove('hidden');
        const titleText = isCopy ? `${item.name} - 副本` : item.name;
        if (editTitle) editTitle.textContent = '试卷编辑';
        if (editSubtitle) editSubtitle.textContent = `${item.mode} · ${item.status}`;
        if (editName) {
            editName.value = titleText;
        }
        if (editModel) {
            editModel.value = item.model;
        }
        if (editDuration) editDuration.value = item.duration || '';
        if (editDistribution) editDistribution.value = item.distribution || '';
        if (editDifficulty) editDifficulty.value = item.difficulty || '';
        if (editMode) editMode.textContent = item.mode;
        if (editStatus) editStatus.textContent = item.status;
        if (editCreated) editCreated.textContent = item.createdAt;

        if (!aiQuestions.length && aiQuestionList) {
            aiQuestionList.innerHTML = '<div class="cascading-empty">暂无题目，请通过 AI 生成或手动插入</div>';
            currentQuestionIndex = -1;
            if (aiCurrentTitle) aiCurrentTitle.textContent = '请选择左侧题目';
        }

        recalcPaperStats();
    };

    setInterval(() => {
        if (!listPanel || listPanel.classList.contains('hidden')) return;
        renderList();
    }, 30000);

    window.addEventListener('paper-library:changed', (e) => {
        try {
            const paper = e?.detail?.paper;
            if (!paper || !paper.id) return;
            try {
                const map = loadPaperLibraryPaperMap();
                map[String(paper.id)] = paper;
                persistPaperLibraryPaperMap(map);
            } catch {
            }
            const stored = loadPaperLibraryStore();
            const idx = stored.findIndex(x => String(x?.id) === String(paper.id));
            const nextItem = paperToListItem(paper, idx >= 0 ? stored[idx] : null);
            const next = stored.slice();
            if (idx >= 0) next[idx] = { ...next[idx], ...nextItem };
            else next.unshift(nextItem);
            persistPaperLibraryStore(next);
            if (!listPanel || listPanel.classList.contains('hidden')) return;
            renderList();
        } catch {
        }
    });

    const loadModelsToSelect = (selectEl) => {
        if (!selectEl) return;
        selectEl.innerHTML = '<option value=\"\">请选择岗位模型</option>';
        let models = [];
        if (window.ModelManager && Array.isArray(window.ModelManager.models)) {
            models = window.ModelManager.models;
        } else if (typeof mockModels !== 'undefined') {
            models = mockModels;
        }
        models.forEach(m => {
            const opt = document.createElement('option');
            opt.value = m.id;
            opt.textContent = m.version ? `${m.name}-${m.version}` : m.name;
            selectEl.appendChild(opt);
        });
    };

    const getAbilityPool = () => {
        if (window.ModelManager && Array.isArray(window.ModelManager.data) && window.ModelManager.data.length) {
            return window.ModelManager.data;
        }
        if (typeof mockAbilities !== 'undefined') {
            return mockAbilities;
        }
        return [];
    };

    const createAiQuestions = (config) => {
        const abilities = getAbilityPool();
        const pickAbilities = (min, max) => {
            const count = Math.max(min, Math.min(max, abilities.length || min));
            const result = [];
            for (let i = 0; i < count; i++) {
                const idx = Math.floor(Math.random() * (abilities.length || 1));
                const item = abilities[idx];
                if (item) result.push(item.name || item.id || '能力点');
            }
            return result;
        };

        const typeMap = [
            { key: 'single', label: '单选题', count: config.single },
            { key: 'multi', label: '多选题', count: config.multi },
            { key: 'judge', label: '判断题', count: config.judge },
            { key: 'blank', label: '填空题', count: config.blank },
            { key: 'essay', label: '问答题', count: config.essay },
            { key: 'material', label: '材料题', count: config.material }
        ];

        const totalQuestions = typeMap.reduce((sum, t) => sum + (t.count || 0), 0) || 1;
        const baseScore = Math.max(1, Math.floor((config.totalScore || 100) / totalQuestions));

        const easy = config.easy || 3;
        const medium = config.medium || 5;
        const hard = config.hard || 2;
        const ratioSum = easy + medium + hard || 1;
        const easyTarget = Math.round(totalQuestions * easy / ratioSum);
        const mediumTarget = Math.round(totalQuestions * medium / ratioSum);
        const hardTarget = totalQuestions - easyTarget - mediumTarget;
        let easyAssigned = 0;
        let mediumAssigned = 0;
        let hardAssigned = 0;

        const qs = [];
        let index = 1;
        typeMap.forEach(t => {
            for (let i = 0; i < (t.count || 0); i++) {
                let abilityMin = 1;
                let abilityMax = 1;
                if (t.key === 'multi' || t.key === 'blank') abilityMax = 2;
                if (t.key === 'essay') abilityMax = 3;
                const abilitiesForQuestion = pickAbilities(abilityMin, abilityMax);
                const q = {
                    id: `q-${t.key}-${index}`,
                    type: t.key,
                    label: `${t.label} ${index}`,
                    stem: `【AI生成】${t.label} 第 ${index} 题：请根据岗位要求作答。`,
                    answer: '',
                    explain: '',
                    abilities: abilitiesForQuestion,
                    score: baseScore,
                    options: [],
                    difficulty: 'medium',
                    source: 'AI_GENERATED'
                };
                if (t.key === 'single' || t.key === 'multi' || t.key === 'judge') {
                    const baseOptions = ['A', 'B', 'C', 'D'].map(letter => ({
                        label: letter,
                        text: `${letter} 选项内容（AI生成）`,
                        correct: letter === 'A'
                    }));
                    if (t.key === 'judge') {
                        q.options = [
                            { label: 'A', text: '正确', correct: true },
                            { label: 'B', text: '错误', correct: false }
                        ];
                    } else {
                        q.options = baseOptions;
                    }
                }
                if (easyAssigned < easyTarget) {
                    q.difficulty = 'easy';
                    easyAssigned += 1;
                } else if (mediumAssigned < mediumTarget) {
                    q.difficulty = 'medium';
                    mediumAssigned += 1;
                } else {
                    q.difficulty = 'hard';
                    hardAssigned += 1;
                }

                qs.push(q);
                index += 1;
            }
        });
        return qs;
    };

    const renumberQuestionsByType = () => {
        const counters = {};
        aiQuestions.forEach(q => {
            counters[q.type] = (counters[q.type] || 0) + 1;
            const label = typeLabels[q.type] || '题目';
            q.label = `${label} ${counters[q.type]}`;
        });
    };

    const recalcPaperStats = () => {
        if (!editScore && !editDistribution && !editDifficulty) return;
        if (!aiQuestions.length) {
            if (editScore) editScore.value = '';
            if (editDistribution) editDistribution.value = '';
            if (editDifficulty) editDifficulty.value = '';
            return;
        }
        let totalScore = 0;
        const typeCount = { single: 0, multi: 0, judge: 0, blank: 0, essay: 0, material: 0 };
        const diffCount = { easy: 0, medium: 0, hard: 0 };

        aiQuestions.forEach(q => {
            totalScore += q.score || 0;
            if (typeCount[q.type] !== undefined) typeCount[q.type] += 1;
            if (diffCount[q.difficulty]) diffCount[q.difficulty] += 1;
        });

        if (editScore) editScore.value = totalScore;

        if (editDistribution) {
            const parts = [];
            Object.keys(typeLabels).forEach(key => {
                if (typeCount[key]) {
                    parts.push(`${typeLabels[key]} ${typeCount[key]}`);
                }
            });
            editDistribution.value = parts.join(' / ');
        }

        if (editDifficulty) {
            const parts = [
                `易${diffCount.easy}`,
                `中${diffCount.medium}`,
                `难${diffCount.hard}`
            ];
            editDifficulty.value = parts.join(' : ');
        }
    };

    const renderQuestionList = () => {
        if (!aiQuestionList) return;
        aiQuestionList.innerHTML = '';
        if (!aiQuestions.length) {
            aiQuestionList.innerHTML = '<div class="cascading-empty">暂无题目，请通过 AI 生成或手动插入</div>';
            return;
        }
        const grouped = {};
        aiQuestions.forEach((q, idx) => {
            (grouped[q.type] = grouped[q.type] || []).push({ q, idx });
        });

        ['single','multi','judge','blank','essay','material'].forEach(type => {
            const items = grouped[type];
            if (!items || !items.length) return;
            const groupDiv = document.createElement('div');
            groupDiv.className = 'paper-ai-type-group';
            const header = document.createElement('div');
            header.className = 'paper-ai-type-header';
            header.textContent = `${typeLabels[type]}（${items.length}题）`;
            groupDiv.appendChild(header);
            const children = document.createElement('div');
            children.className = 'paper-ai-type-children';
            items.forEach(({ q, idx }) => {
                const div = document.createElement('div');
                div.className = 'paper-ai-question-item' + (idx === currentQuestionIndex ? ' active' : '');
                div.dataset.index = String(idx);
                div.innerHTML = `<span>${q.label}</span>`;
                children.appendChild(div);
            });
            groupDiv.appendChild(children);
            aiQuestionList.appendChild(groupDiv);
        });
    };

    const renderAbilityTags = (abilities) => {
        if (!aiAbilities) return;
        aiAbilities.innerHTML = '';
        (abilities || []).forEach(name => {
            const span = document.createElement('span');
            span.className = 'qb-tag';
            span.textContent = name;
            aiAbilities.appendChild(span);
        });
    };

    const renderOptions = (q) => {
        if (!aiOptionsSection || !aiOptionsContainer) return;
        if (!q || !q.options || !q.options.length) {
            aiOptionsSection.style.display = 'none';
            aiOptionsContainer.innerHTML = '';
            return;
        }
        aiOptionsSection.style.display = 'block';
        aiOptionsContainer.innerHTML = '';
        q.options.forEach((opt, idx) => {
            const div = document.createElement('div');
            div.className = 'option-item';
            div.innerHTML = `
                <div class="option-label">${opt.label || String.fromCharCode(65 + idx)}</div>
                <input type="text" class="option-input" value="${opt.text || ''}">
                <label class="checkbox-label" style="margin-left: 8px">
                    <input type="${q.type === 'multi' ? 'checkbox' : 'radio'}" name="ai-option-correct" ${opt.correct ? 'checked' : ''}>
                    正确答案
                </label>
            `;
            aiOptionsContainer.appendChild(div);
        });
    };

    const loadQuestionToEditor = (index) => {
        if (index < 0 || index >= aiQuestions.length) return;
        currentQuestionIndex = index;
        const q = aiQuestions[index];
        renderQuestionList();
        if (aiCurrentTitle) aiCurrentTitle.textContent = q.label;
        if (aiStem) aiStem.textContent = q.stem;
        if (aiAnswer) aiAnswer.value = q.answer || '';
        if (aiExplain) aiExplain.value = q.explain || '';
        if (aiScoreInput) aiScoreInput.value = q.score;
        renderAbilityTags(q.abilities);
        renderOptions(q);

        const detail = document.getElementById('paper-ai-detail');
        const toggleBtn = document.getElementById('paper-ai-toggle-detail');
        detailExpanded = false;
        if (detail) detail.classList.add('collapsed');
        if (toggleBtn) toggleBtn.textContent = '展开整题';
    };

    hydratePaperLibraryStoreFromBackend().finally(() => renderList());

    view.addEventListener('click', async (event) => {
        const closeInviteBtn = event.target.closest('[data-close-paper-invite]');
        if (closeInviteBtn) {
            closeInviteModal();
            return;
        }

        const inviteModeBtn = event.target.closest('[data-paper-invite-mode]');
        if (inviteModeBtn) {
            const modal = document.getElementById('paper-invite-modal');
            if (!modal) return;
            const mode = inviteModeBtn.dataset.paperInviteMode;
            const linkPanel = modal.querySelector('#paper-invite-link-panel');
            const qrPanel = modal.querySelector('#paper-invite-qr-panel');
            linkPanel?.classList.toggle('hidden', mode !== 'link');
            qrPanel?.classList.toggle('hidden', mode !== 'qr');
            return;
        }

        const copyInviteBtn = event.target.closest('[data-paper-invite-copy-link]');
        if (copyInviteBtn) {
            const modal = document.getElementById('paper-invite-modal');
            if (!modal) return;
            const input = modal.querySelector('#paper-invite-link-input');
            const text = input ? input.value : '';
            copyText(text).then(ok => {
                window.UiDialog?.toast?.(ok ? '链接已复制' : '复制失败', { type: ok ? 'success' : 'error' });
            });
            return;
        }

        const saveQrBtn = event.target.closest('[data-paper-invite-save-qr]');
        if (saveQrBtn) {
            saveQrFromModal();
            return;
        }

        const openModalBtn = event.target.closest('[data-open-paper-modal]');
        if (openModalBtn) {
            const modal = document.getElementById('paper-create-modal');
            if (modal) modal.classList.remove('hidden');
            return;
        }

        const closeModalBtn = event.target.closest('[data-close-paper-modal]');
        if (closeModalBtn) {
            const modal = document.getElementById('paper-create-modal');
            if (modal) modal.classList.add('hidden');
            return;
        }

        const modeBtn = event.target.closest('[data-paper-mode]');
        if (modeBtn) {
            const modal = document.getElementById('paper-create-modal');
            if (modal) modal.classList.add('hidden');
            const mode = modeBtn.dataset.paperMode;
            if (mode === 'ai' && aiConfigModal) {
                loadModelsToSelect(aiModelSelect);
                aiNameInput && (aiNameInput.value = '');
                aiTotalScoreInput && (aiTotalScoreInput.value = '100');
                if (aiLoading) aiLoading.classList.add('hidden');
                aiConfigModal.classList.remove('hidden');
            } else if (mode === 'manual' && manualConfigModal) {
                loadModelsToSelect(manualModelSelect);
                manualNameInput && (manualNameInput.value = '');
                manualTotalScoreInput && (manualTotalScoreInput.value = '100');
                manualConfigModal.classList.remove('hidden');
            }
            return;
        }

        const closeDetailBtn = event.target.closest('[data-close-paper-detail]');
        if (closeDetailBtn && detailPanel) {
            detailPanel.classList.add('hidden');
            return;
        }

        const saveClick = event.target.closest('[data-paper-edit-save]');
        if (saveClick) {
            const modal = document.getElementById('paper-save-confirm-modal');
            if (modal) modal.classList.remove('hidden');
            return;
        }

        const closeAiConfigBtn = event.target.closest('[data-close-ai-config]');
        if (closeAiConfigBtn && aiConfigModal) {
            aiConfigModal.classList.add('hidden');
            return;
        }

        const closeManualConfigBtn = event.target.closest('[data-close-manual-config]');
        if (closeManualConfigBtn && manualConfigModal) {
            manualConfigModal.classList.add('hidden');
            return;
        }

        const closePaperSaveBtn = event.target.closest('[data-close-paper-save]');
        if (closePaperSaveBtn) {
            const modal = document.getElementById('paper-save-confirm-modal');
            if (modal) modal.classList.add('hidden');
            return;
        }

        const aiGenerateBtn = event.target.closest('[data-ai-generate]');
        if (aiGenerateBtn && aiConfigModal) {
            const modelId = aiModelSelect ? aiModelSelect.value : '';
            const pickedModel = (window.ModelManager?.models || (typeof mockModels !== 'undefined' ? mockModels : [])).find(m => m.id === modelId);
            const modelName = pickedModel ? (pickedModel.version ? `${pickedModel.name}-${pickedModel.version}` : pickedModel.name) : '';
            const name = aiNameInput ? aiNameInput.value.trim() : '';
            const totalScore = parseInt(aiTotalScoreInput ? aiTotalScoreInput.value : '100', 10) || 100;
            const easy = parseInt(document.getElementById('paper-ai-easy')?.value || '0', 10) || 0;
            const medium = parseInt(document.getElementById('paper-ai-medium')?.value || '0', 10) || 0;
            const hard = parseInt(document.getElementById('paper-ai-hard')?.value || '0', 10) || 0;
            if (easy + medium + hard !== 100) {
                window.UiDialog?.toast?.('难度比例请按百分比填写，且总和需为 100', { type: 'warning' });
                return;
            }
            const config = {
                modelId,
                modelName,
                name: name || 'AI 生成试卷',
                totalScore,
                single: parseInt(document.getElementById('paper-ai-single-count').value || '0', 10) || 0,
                multi: parseInt(document.getElementById('paper-ai-multi-count').value || '0', 10) || 0,
                judge: parseInt(document.getElementById('paper-ai-judge-count').value || '0', 10) || 0,
                blank: parseInt(document.getElementById('paper-ai-blank-count').value || '0', 10) || 0,
                essay: parseInt(document.getElementById('paper-ai-essay-count').value || '0', 10) || 0,
                material: parseInt(document.getElementById('paper-ai-material-count').value || '0', 10) || 0,
                easy,
                medium,
                hard
            };

            if (aiLoading) aiLoading.classList.remove('hidden');
            aiGenerateBtn.disabled = true;

            setTimeout(() => {
                aiQuestions = createAiQuestions(config);
                renumberQuestionsByType();
                if (aiConfigModal) aiConfigModal.classList.add('hidden');
                if (aiLoading) aiLoading.classList.add('hidden');
                aiGenerateBtn.disabled = false;

                const id = `paper-ai-${Date.now()}`;
                const newItem = {
                    id,
                    name: config.name,
                    mode: 'AI 智能组卷',
                    status: '未发布',
                    model: config.modelName || 'AI 岗位模型',
                    totalScore: config.totalScore,
                    createdAt: new Date().toISOString().slice(0, 16).replace('T', ' ')
                };
                data.unshift(newItem);
                renderList();
                const payload = {
                    paper: newItem,
                    config,
                    questions: aiQuestions
                };
                try {
                    const paperDoc = { ...(newItem || {}), id, name: String(config.name || newItem.name || 'AI 生成试卷'), type: 'evaluation', questions: aiQuestions || [] };
                    const markingPaper = window.QuestionSchemaAdapter?.paperToMarkingPaper?.(paperDoc) || null;
                    apiRequest('/api/papers/upsert', {
                        method: 'POST',
                        body: JSON.stringify({
                            id,
                            name: paperDoc.name,
                            type: 'evaluation',
                            status: 'draft',
                            paper: paperDoc,
                            markingPaper,
                            groupId: 999999,
                            folderId: null
                        })
                    }).catch(() => {});
                } catch {
                }
                window.location.href = `paper-ai.html?${new URLSearchParams({ paperId: id }).toString()}`;
            }, 1200);
            return;
        }

        const manualCreateBtn = event.target.closest('[data-manual-create]');
        if (manualCreateBtn && manualConfigModal) {
            const modelId = manualModelSelect ? manualModelSelect.value : '';
            const modelsSource = (window.ModelManager?.models || (typeof mockModels !== 'undefined' ? mockModels : [])) || [];
            const pickedModel = modelsSource.find(m => m.id === modelId);
            const modelName = pickedModel ? (pickedModel.version ? `${pickedModel.name}-${pickedModel.version}` : pickedModel.name) : '';
            const name = manualNameInput ? manualNameInput.value.trim() : '';
            const totalScore = parseInt(manualTotalScoreInput ? manualTotalScoreInput.value : '100', 10) || 100;
            const paperName = name || '手动组卷试卷';

            aiQuestions = [];
            currentQuestionIndex = -1;

            const id = `paper-manual-${Date.now()}`;
            const newItem = {
                id,
                name: paperName,
                mode: '手动组卷',
                status: '未发布',
                model: modelName || '手动组卷岗位模型',
                totalScore,
                createdAt: new Date().toISOString().slice(0, 16).replace('T', ' ')
            };

            data.unshift(newItem);
            renderList();
            if (manualConfigModal) manualConfigModal.classList.add('hidden');
            const params = new URLSearchParams({
                paperId: id,
                name: paperName,
                modelName: modelName || '',
                totalScore: String(totalScore)
            });
            try {
                const paperDoc = { ...(newItem || {}), id, name: paperName, type: 'evaluation', questions: [] };
                const markingPaper = window.QuestionSchemaAdapter?.paperToMarkingPaper?.(paperDoc) || null;
                apiRequest('/api/papers/upsert', {
                    method: 'POST',
                    body: JSON.stringify({
                        id,
                        name: paperName,
                        type: 'evaluation',
                        status: 'draft',
                        paper: paperDoc,
                        markingPaper,
                        groupId: 999999,
                        folderId: null
                    })
                }).catch(() => {});
            } catch {
            }
            window.location.href = `paper-manual.html?${params.toString()}`;
            return;
        }

        const saveModeBtn = event.target.closest('[data-paper-save-mode]');
        if (saveModeBtn) {
            const modal = document.getElementById('paper-save-confirm-modal');
            if (modal) modal.classList.add('hidden');
            const mode = saveModeBtn.dataset.paperSaveMode;
            const payload = {
                paper: {
                    name: editName ? editName.value : '',
                    model: editModel ? editModel.value : '',
                    totalScore: editScore ? Number(editScore.value || 0) : 0,
                    distribution: editDistribution ? editDistribution.value : '',
                    difficulty: editDifficulty ? editDifficulty.value : ''
                },
                questions: aiQuestions.map(q => ({
                    id: q.id,
                    type: q.type,
                    label: q.label,
                    stem: q.stem,
                    answer: q.answer,
                    explain: q.explain,
                    abilities: q.abilities,
                    score: q.score,
                    difficulty: q.difficulty,
                    source: q.source || 'AI_GENERATED'
                }))
            };
            if (mode === 'with-bank') {
                console.log('保存并写入题库管理：', payload);
                window.UiDialog?.toast?.('已保存试卷，并写入题库管理（已保留来源标记）。', { type: 'success' });
            } else {
                console.log('仅保存试卷（不写入题库）：', payload);
                window.UiDialog?.toast?.('已保存试卷（未写入题库管理）。', { type: 'success' });
            }
            showList();
            return;
        }

        const refBtn = event.target.closest('[data-paper-refcount]');
        if (refBtn) {
            const row = refBtn.closest('tr');
            if (!row) return;
            const item = data.find(d => d.id === row.dataset.id);
            if (!item) return;
            const refs = getPaperRefHomeworks(item.id).map(it => ({
                name: String(it?.name || ''),
                questionCount: Number(it?.questionCount) || 0,
                updatedAt: String(it?.updatedAt || ''),
                creator: String(it?.creator || '')
            }));
            openRefDetailModal({
                title: '引用详情',
                columns: [
                    { key: 'name', label: '作业名称' },
                    { key: 'questionCount', label: '题目数量' },
                    { key: 'updatedAt', label: '最近修改' },
                    { key: 'creator', label: '创建者' }
                ],
                rows: refs
            });
            return;
        }

        const actionBtn = event.target.closest('[data-paper-action]');
        if (actionBtn) {
            if (actionBtn.classList.contains('disabled')) return;
            const row = actionBtn.closest('tr');
            if (!row) return;
            const item = data.find(d => d.id === row.dataset.id);
            if (!item) return;
            const action = actionBtn.dataset.paperAction;
            if (action === 'detail') {
                try {
                    loadExamTimeConfig(item);
                    item.status = computeStatusFromExamTime(item);
                } catch {
                }
                try {
                    window.location.href = `paper-detail.html?${new URLSearchParams({ paperId: item.id }).toString()}`;
                } catch {
                    window.location.href = `paper-detail.html?paperId=${encodeURIComponent(item.id)}`;
                }
                return;
            }
            if (action === 'copy') {
                openCopyNameModal(item);
                return;
            }
            if (action === 'edit') {
                if (window.PaperLibrary && typeof window.PaperLibrary.openEditorById === 'function') {
                    window.PaperLibrary.openEditorById(item.id);
                }
                return;
            }
            if (action === 'delete') {
                const ok = await (window.UiDialog?.confirm?.(`确认删除试卷「${item.name}」？`) ?? Promise.resolve(confirm(`确认删除试卷「${item.name}」？`)));
                if (!ok) return;
                // 删除优先走后端（可验收：刷新后仍不存在）
                try {
                    await apiRequest(`/api/papers/${encodeURIComponent(String(item.id))}`, { method: 'DELETE' });
                } catch (e) {
                    window.UiDialog?.toast?.(`删除失败：${e?.message || e}`, { type: 'error' });
                    return;
                }
                const index = data.findIndex(d => d.id === item.id);
                if (index !== -1) {
                    data.splice(index, 1);
                    try {
                        const stored = loadPaperLibraryStore().filter(x => String(x?.id) !== String(item.id));
                        persistPaperLibraryStore(stored);
                    } catch {
                    }
                    try {
                        const map = loadPaperLibraryPaperMap();
                        delete map[String(item.id)];
                        persistPaperLibraryPaperMap(map);
                    } catch {
                    }
                    renderList();
                }
                return;
            }
        }

        if (event.target && event.target.id === 'paper-copy-name-confirm') {
            const modal = document.getElementById('paper-copy-name-modal');
            if (!modal) return;
            const msg = modal.querySelector('#paper-copy-name-msg');
            const input = modal.querySelector('#paper-copy-name-input');
            const name = String(input?.value || '').trim();
            if (!name) {
                if (msg) msg.textContent = '请输入试卷名称';
                return;
            }
            if (!pendingCopyItem || !pendingCopyItem.id) {
                modal.classList.add('hidden');
                return;
            }
            const src = pendingCopyItem;
            const id = `paper-${Date.now()}`;
            let srcPaper = null;
            try {
                const map = loadPaperLibraryPaperMap();
                srcPaper = map[String(src.id)] || null;
            } catch {
                srcPaper = null;
            }
            // 若本地缓存不存在，则从后端拉取试卷 JSON 进行复制（避免复制出空试卷）
            if (!srcPaper) {
                try {
                    srcPaper = await apiRequest(`/api/papers/${encodeURIComponent(String(src.id))}`);
                } catch {
                    srcPaper = null;
                }
            }
            let paper = null;
            if (srcPaper) {
                try { paper = JSON.parse(JSON.stringify(srcPaper)); } catch { paper = null; }
            }
            if (!paper) {
                paper = {
                    id: src.id,
                    type: src.paperType === 'evaluation' ? 'evaluation' : 'normal',
                    name: src.name,
                    modelId: '',
                    modelLabel: src.model || '',
                    status: src.status === '已发布' ? 'published' : 'draft',
                    typeOrder: ['single', 'multi', 'judge', 'blank', 'essay', 'material'],
                    questions: [],
                    scoring: {
                        mode: 'by_type',
                        byType: { single: 2, multi: 2, judge: 1, blank: 2, essay: 5 },
                        targetTotal: ''
                    }
                };
            }
            paper.id = id;
            paper.name = name;
            paper.status = 'draft';
            if (paper.type === 'normal') {
                paper.modelId = '';
                paper.modelLabel = '';
            }
            try {
                const map = loadPaperLibraryPaperMap();
                map[String(id)] = paper;
                persistPaperLibraryPaperMap(map);
            } catch {
            }
            try {
                const stored = loadPaperLibraryStore();
                stored.unshift(paperToListItem(paper, { createdAt: fmtNow() }));
                persistPaperLibraryStore(stored);
            } catch {
            }
            pendingCopyItem = null;
            modal.classList.add('hidden');
            renderList();
            return;
        }

        const editBackBtn = event.target.closest('[data-paper-edit-back]');
        if (editBackBtn) {
            showList();
            return;
        }

        if (aiQuestionList && event.target.closest('#paper-ai-question-list')) {
            const item = event.target.closest('.paper-ai-question-item');
            if (item && item.dataset.index) {
                const idx = parseInt(item.dataset.index, 10);
                loadQuestionToEditor(idx);
                return;
            }
        }

        if (event.target.id === 'paper-ai-add-question') {
            const q = {
                id: `q-manual-${Date.now()}`,
                type: 'essay',
                label: `问答题 ${aiQuestions.length + 1}`,
                stem: '请在此编写新的题目。',
                answer: '',
                explain: '',
                abilities: [],
                score: 5,
                options: [],
                difficulty: 'medium',
                source: 'MANUAL'
            };
            aiQuestions.push(q);
            renumberQuestionsByType();
            loadQuestionToEditor(aiQuestions.length - 1);
            recalcPaperStats();
            return;
        }

        if (event.target.id === 'paper-ai-regenerate' && currentQuestionIndex >= 0) {
            const q = aiQuestions[currentQuestionIndex];
            const btn = document.getElementById('paper-ai-regenerate');
            if (btn) btn.disabled = true;
            if (aiStem) aiStem.textContent = '生成中，请稍候…';
            setTimeout(() => {
                q.stem = `【重新生成】${q.label}：请根据最新的岗位能力要求作答。`;
                loadQuestionToEditor(currentQuestionIndex);
                if (btn) btn.disabled = false;
            }, 1200);
            return;
        }

        if (event.target.id === 'paper-ai-delete' && currentQuestionIndex >= 0) {
            aiQuestions.splice(currentQuestionIndex, 1);
            if (aiQuestions.length === 0) {
                currentQuestionIndex = -1;
            } else if (currentQuestionIndex >= aiQuestions.length) {
                currentQuestionIndex = aiQuestions.length - 1;
            }
            renderQuestionList();
            if (currentQuestionIndex >= 0) {
                loadQuestionToEditor(currentQuestionIndex);
            } else if (aiCurrentTitle) {
                aiCurrentTitle.textContent = '请选择左侧题目';
                aiStem && (aiStem.textContent = '');
                aiAnswer && (aiAnswer.value = '');
                aiExplain && (aiExplain.value = '');
                aiAbilities && (aiAbilities.innerHTML = '');
                aiScoreInput && (aiScoreInput.value = '');
                renderOptions(null);
            }
            renumberQuestionsByType();
            recalcPaperStats();
            return;
        }

        if (event.target.id === 'paper-ai-move-up' && currentQuestionIndex >= 0) {
            const current = aiQuestions[currentQuestionIndex];
            for (let i = currentQuestionIndex - 1; i >= 0; i--) {
                if (aiQuestions[i].type === current.type) {
                    const tmp = aiQuestions[i];
                    aiQuestions[i] = current;
                    aiQuestions[currentQuestionIndex] = tmp;
                    currentQuestionIndex = i;
                    renumberQuestionsByType();
                    renderQuestionList();
                    loadQuestionToEditor(currentQuestionIndex);
                    recalcPaperStats();
                    break;
                }
            }
            return;
        }

        if (event.target.id === 'paper-ai-move-down' && currentQuestionIndex >= 0) {
            const current = aiQuestions[currentQuestionIndex];
            for (let i = currentQuestionIndex + 1; i < aiQuestions.length; i++) {
                if (aiQuestions[i].type === current.type) {
                    const tmp = aiQuestions[i];
                    aiQuestions[i] = current;
                    aiQuestions[currentQuestionIndex] = tmp;
                    currentQuestionIndex = i;
                    renumberQuestionsByType();
                    renderQuestionList();
                    loadQuestionToEditor(currentQuestionIndex);
                    recalcPaperStats();
                    break;
                }
            }
            return;
        }

        if (event.target.id === 'paper-ai-toggle-detail') {
            const detail = document.getElementById('paper-ai-detail');
            if (!detail) return;
            detailExpanded = !detailExpanded;
            detail.classList.toggle('collapsed', !detailExpanded);
            event.target.textContent = detailExpanded ? '收起整题' : '展开整题';
            return;
        }

    });

    document.getElementById('paper-search-btn')?.addEventListener('click', renderList);
    searchInput?.addEventListener('input', renderList);
    statusFilter?.addEventListener('change', renderList);
    typeFilter?.addEventListener('change', renderList);
    modeFilter?.addEventListener('change', renderList);
    createdSortTh?.addEventListener('click', () => {
        createdSortDir = createdSortDir === 'asc' ? 'desc' : 'asc';
        syncCreatedSortTh();
        renderList();
    });
    showList();

    try {
        const openId = sessionStorage.getItem('paperLibraryOpenEditorId');
        if (openId) {
            sessionStorage.removeItem('paperLibraryOpenEditorId');
            window.dispatchEvent(new CustomEvent('subModuleChanged', { detail: { subModuleId: 'paper-mgmt' } }));
            setTimeout(() => {
                window.PaperLibrary?.openEditorById?.(openId);
            }, 0);
        }
    } catch {
    }
}
