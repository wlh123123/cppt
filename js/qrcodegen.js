/*
 * QR Code generator library (minimal) based on Nayuki's "QR Code generator" project.
 * License: MIT
 * Source: https://www.nayuki.io/page/qr-code-generator-library
 *
 * Notes for this repo:
 * - Used by js/main.js to generate share-link QR codes without external CDN dependencies.
 * - Exposes `window.qrcodegen` with { QrCode }.
 */

(function () {
  'use strict';

  function QrCode(version, errCorLvl, dataCodewords, mask) {
    this.version = version;
    this.errorCorrectionLevel = errCorLvl;
    this.mask = mask;
    this.size = version * 4 + 17;
    this.modules = [];
    for (let i = 0; i < this.size; i++) {
      const row = [];
      for (let j = 0; j < this.size; j++) row.push(null);
      this.modules.push(row);
    }
    this.isFunction = [];
    for (let i = 0; i < this.size; i++) {
      const row = [];
      for (let j = 0; j < this.size; j++) row.push(false);
      this.isFunction.push(row);
    }
    this.drawFunctionPatterns();
    const allCodewords = this.addEccAndInterleave(dataCodewords);
    this.drawCodewords(allCodewords);
    this.applyMask(mask);
    this.drawFormatBits(mask);
    if (version >= 7) this.drawVersion();
  }

  QrCode.Ecc = {
    LOW: { ordinal: 0, formatBits: 1 },
    MEDIUM: { ordinal: 1, formatBits: 0 },
    QUARTILE: { ordinal: 2, formatBits: 3 },
    HIGH: { ordinal: 3, formatBits: 2 }
  };

  QrCode.encodeText = function (text, ecl) {
    const segs = QrSegment.makeSegments(text);
    return QrCode.encodeSegments(segs, ecl);
  };

  QrCode.encodeSegments = function (segs, ecl, minVersion, maxVersion, mask, boostEcl) {
    if (minVersion == null) minVersion = 1;
    if (maxVersion == null) maxVersion = 40;
    if (mask == null) mask = -1;
    if (boostEcl == null) boostEcl = true;
    if (minVersion < 1 || minVersion > maxVersion || maxVersion > 40 || mask < -1 || mask > 7) {
      throw new RangeError('invalid value');
    }

    let version;
    let dataUsedBits;
    for (version = minVersion; ; version++) {
      const dataCapacityBits = QrCode.getNumDataCodewords(version, ecl) * 8;
      dataUsedBits = QrSegment.getTotalBits(segs, version);
      if (dataUsedBits != null && dataUsedBits <= dataCapacityBits) break;
      if (version >= maxVersion) throw new RangeError('data too long');
    }

    if (boostEcl) {
      for (const newEcl of [QrCode.Ecc.MEDIUM, QrCode.Ecc.QUARTILE, QrCode.Ecc.HIGH]) {
        if (newEcl.ordinal <= ecl.ordinal) continue;
        if (dataUsedBits <= QrCode.getNumDataCodewords(version, newEcl) * 8) ecl = newEcl;
      }
    }

    const bb = [];
    for (const seg of segs) {
      appendBits(seg.mode.modeBits, 4, bb);
      appendBits(seg.numChars, seg.mode.numCharCountBits(version), bb);
      for (const b of seg.data) bb.push(b);
    }

    const dataCapacityBits = QrCode.getNumDataCodewords(version, ecl) * 8;
    appendBits(0, Math.min(4, dataCapacityBits - bb.length), bb);
    appendBits(0, (8 - (bb.length % 8)) % 8, bb);
    for (let padByte = 0xEC; bb.length < dataCapacityBits; padByte ^= 0xEC ^ 0x11) {
      appendBits(padByte, 8, bb);
    }

    const dataCodewords = [];
    for (let i = 0; i < bb.length; i += 8) {
      let x = 0;
      for (let j = 0; j < 8; j++) x = (x << 1) | bb[i + j];
      dataCodewords.push(x);
    }

    let bestMask = 0;
    let bestPenalty = Infinity;
    if (mask === -1) {
      for (let i = 0; i < 8; i++) {
        const qr = new QrCode(version, ecl, dataCodewords, i);
        const penalty = qr.getPenaltyScore();
        if (penalty < bestPenalty) {
          bestPenalty = penalty;
          bestMask = i;
        }
      }
    } else {
      bestMask = mask;
    }
    return new QrCode(version, ecl, dataCodewords, bestMask);
  };

  QrCode.prototype.getModule = function (x, y) {
    if (x < 0 || y < 0 || x >= this.size || y >= this.size) return false;
    return this.modules[y][x] === true;
  };

  QrCode.getNumDataCodewords = function (ver, ecl) {
    return Math.floor((QrCode.getNumRawDataModules(ver) / 8)) - QrCode.ECC_CODEWORDS_PER_BLOCK[ecl.ordinal][ver] * QrCode.NUM_ERROR_CORRECTION_BLOCKS[ecl.ordinal][ver];
  };

  QrCode.getNumRawDataModules = function (ver) {
    if (ver < 1 || ver > 40) throw new RangeError('version');
    let result = (16 * ver + 128) * ver + 64;
    if (ver >= 2) {
      const numAlign = Math.floor(ver / 7) + 2;
      result -= (25 * numAlign - 10) * numAlign - 55;
      if (ver >= 7) result -= 36;
    }
    return result;
  };

  QrCode.prototype.drawFunctionPatterns = function () {
    for (let i = 0; i < this.size; i++) {
      this.setFunctionModule(6, i, i % 2 === 0);
      this.setFunctionModule(i, 6, i % 2 === 0);
    }
    this.drawFinderPattern(3, 3);
    this.drawFinderPattern(this.size - 4, 3);
    this.drawFinderPattern(3, this.size - 4);
    const alignPatPos = QrCode.getAlignmentPatternPositions(this.version);
    const numAlign = alignPatPos.length;
    for (let i = 0; i < numAlign; i++) {
      for (let j = 0; j < numAlign; j++) {
        if ((i === 0 && j === 0) || (i === 0 && j === numAlign - 1) || (i === numAlign - 1 && j === 0)) continue;
        this.drawAlignmentPattern(alignPatPos[i], alignPatPos[j]);
      }
    }
    this.drawFormatBits(0);
    this.setFunctionModule(this.size - 8, 8, true);
  };

  QrCode.prototype.drawFormatBits = function (mask) {
    const data = (this.errorCorrectionLevel.formatBits << 3) | mask;
    let rem = data;
    for (let i = 0; i < 10; i++) rem = (rem << 1) ^ (((rem >>> 9) & 1) * 0x537);
    const bits = ((data << 10) | rem) ^ 0x5412;
    for (let i = 0; i <= 5; i++) this.setFunctionModule(8, i, getBit(bits, i));
    this.setFunctionModule(8, 7, getBit(bits, 6));
    this.setFunctionModule(8, 8, getBit(bits, 7));
    this.setFunctionModule(7, 8, getBit(bits, 8));
    for (let i = 9; i < 15; i++) this.setFunctionModule(14 - i, 8, getBit(bits, i));
    for (let i = 0; i < 8; i++) this.setFunctionModule(this.size - 1 - i, 8, getBit(bits, i));
    for (let i = 8; i < 15; i++) this.setFunctionModule(8, this.size - 15 + i, getBit(bits, i));
    this.setFunctionModule(8, this.size - 8, true);
  };

  QrCode.prototype.drawVersion = function () {
    let rem = this.version;
    for (let i = 0; i < 12; i++) rem = (rem << 1) ^ (((rem >>> 11) & 1) * 0x1F25);
    const bits = (this.version << 12) | rem;
    for (let i = 0; i < 18; i++) {
      const bit = getBit(bits, i);
      const a = this.size - 11 + (i % 3);
      const b = Math.floor(i / 3);
      this.setFunctionModule(a, b, bit);
      this.setFunctionModule(b, a, bit);
    }
  };

  QrCode.prototype.drawFinderPattern = function (x, y) {
    for (let dy = -4; dy <= 4; dy++) {
      for (let dx = -4; dx <= 4; dx++) {
        const dist = Math.max(Math.abs(dx), Math.abs(dy));
        const xx = x + dx;
        const yy = y + dy;
        if (0 <= xx && xx < this.size && 0 <= yy && yy < this.size) {
          this.setFunctionModule(xx, yy, dist !== 2 && dist !== 4);
        }
      }
    }
  };

  QrCode.prototype.drawAlignmentPattern = function (x, y) {
    for (let dy = -2; dy <= 2; dy++) {
      for (let dx = -2; dx <= 2; dx++) {
        this.setFunctionModule(x + dx, y + dy, Math.max(Math.abs(dx), Math.abs(dy)) !== 1);
      }
    }
  };

  QrCode.getAlignmentPatternPositions = function (ver) {
    if (ver === 1) return [];
    const numAlign = Math.floor(ver / 7) + 2;
    const step = (ver === 32) ? 26 : Math.ceil((ver * 4 + 17 - 13) / (numAlign * 2 - 2)) * 2;
    const result = [6];
    for (let pos = ver * 4 + 17 - 7; result.length < numAlign; pos -= step) result.splice(1, 0, pos);
    return result;
  };

  QrCode.prototype.setFunctionModule = function (x, y, isBlack) {
    this.modules[y][x] = isBlack;
    this.isFunction[y][x] = true;
  };

  QrCode.prototype.addEccAndInterleave = function (data) {
    const ver = this.version;
    const ecl = this.errorCorrectionLevel;
    const numBlocks = QrCode.NUM_ERROR_CORRECTION_BLOCKS[ecl.ordinal][ver];
    const blockEccLen = QrCode.ECC_CODEWORDS_PER_BLOCK[ecl.ordinal][ver];
    const rawCodewords = Math.floor(QrCode.getNumRawDataModules(ver) / 8);
    const numShortBlocks = numBlocks - (rawCodewords % numBlocks);
    const shortBlockLen = Math.floor(rawCodewords / numBlocks);
    const blocks = [];
    let k = 0;
    const rs = new ReedSolomonGenerator(blockEccLen);
    for (let i = 0; i < numBlocks; i++) {
      const datLen = shortBlockLen - blockEccLen + (i < numShortBlocks ? 0 : 1);
      const dat = data.slice(k, k + datLen);
      k += datLen;
      const ecc = rs.getRemainder(dat);
      if (i < numShortBlocks) dat.push(0);
      blocks.push(dat.concat(ecc));
    }
    const result = [];
    for (let i = 0; i < blocks[0].length; i++) {
      for (let j = 0; j < blocks.length; j++) {
        if (i !== shortBlockLen - blockEccLen || j >= numShortBlocks) result.push(blocks[j][i]);
      }
    }
    return result;
  };

  QrCode.prototype.drawCodewords = function (data) {
    let i = 0;
    for (let right = this.size - 1; right >= 1; right -= 2) {
      if (right === 6) right = 5;
      for (let vert = 0; vert < this.size; vert++) {
        for (let j = 0; j < 2; j++) {
          const x = right - j;
          const y = ((right + 1) & 2) === 0 ? this.size - 1 - vert : vert;
          if (!this.isFunction[y][x] && i < data.length * 8) {
            this.modules[y][x] = getBit(data[i >>> 3], 7 - (i & 7));
            i++;
          }
        }
      }
    }
  };

  QrCode.prototype.applyMask = function (mask) {
    for (let y = 0; y < this.size; y++) {
      for (let x = 0; x < this.size; x++) {
        if (this.isFunction[y][x]) continue;
        let invert = false;
        switch (mask) {
          case 0: invert = (x + y) % 2 === 0; break;
          case 1: invert = y % 2 === 0; break;
          case 2: invert = x % 3 === 0; break;
          case 3: invert = (x + y) % 3 === 0; break;
          case 4: invert = (Math.floor(x / 3) + Math.floor(y / 2)) % 2 === 0; break;
          case 5: invert = (x * y) % 2 + (x * y) % 3 === 0; break;
          case 6: invert = ((x * y) % 2 + (x * y) % 3) % 2 === 0; break;
          case 7: invert = ((x + y) % 2 + (x * y) % 3) % 2 === 0; break;
          default: throw new RangeError('mask');
        }
        if (invert) this.modules[y][x] = !this.modules[y][x];
      }
    }
  };

  QrCode.prototype.getPenaltyScore = function () {
    let result = 0;
    for (let y = 0; y < this.size; y++) {
      let runColor = false;
      let runX = 0;
      const row = this.modules[y];
      for (let x = 0; x < this.size; x++) {
        const color = row[x];
        if (x === 0) {
          runColor = color;
          runX = 1;
        } else if (color === runColor) {
          runX++;
          if (runX === 5) result += 3;
          else if (runX > 5) result++;
        } else {
          runColor = color;
          runX = 1;
        }
      }
    }
    for (let x = 0; x < this.size; x++) {
      let runColor = false;
      let runY = 0;
      for (let y = 0; y < this.size; y++) {
        const color = this.modules[y][x];
        if (y === 0) {
          runColor = color;
          runY = 1;
        } else if (color === runColor) {
          runY++;
          if (runY === 5) result += 3;
          else if (runY > 5) result++;
        } else {
          runColor = color;
          runY = 1;
        }
      }
    }
    for (let y = 0; y < this.size - 1; y++) {
      for (let x = 0; x < this.size - 1; x++) {
        const c = this.modules[y][x];
        if (c === this.modules[y][x + 1] && c === this.modules[y + 1][x] && c === this.modules[y + 1][x + 1]) result += 3;
      }
    }
    const pattern1 = [true, false, true, true, true, false, true, false, false, false, false];
    const pattern2 = [false, false, false, false, true, false, true, true, true, false, true];
    for (let y = 0; y < this.size; y++) {
      for (let x = 0; x < this.size - 10; x++) {
        let match1 = true;
        let match2 = true;
        for (let k = 0; k < 11; k++) {
          const v = this.modules[y][x + k];
          if (v !== pattern1[k]) match1 = false;
          if (v !== pattern2[k]) match2 = false;
        }
        if (match1 || match2) result += 40;
      }
    }
    for (let x = 0; x < this.size; x++) {
      for (let y = 0; y < this.size - 10; y++) {
        let match1 = true;
        let match2 = true;
        for (let k = 0; k < 11; k++) {
          const v = this.modules[y + k][x];
          if (v !== pattern1[k]) match1 = false;
          if (v !== pattern2[k]) match2 = false;
        }
        if (match1 || match2) result += 40;
      }
    }
    let black = 0;
    for (let y = 0; y < this.size; y++) {
      for (let x = 0; x < this.size; x++) if (this.modules[y][x]) black++;
    }
    const total = this.size * this.size;
    const k = Math.abs(black * 20 - total * 10) / total;
    result += Math.floor(k) * 10;
    return result;
  };

  function getBit(x, i) {
    return ((x >>> i) & 1) !== 0;
  }

  function appendBits(val, len, bb) {
    for (let i = len - 1; i >= 0; i--) bb.push(getBit(val, i) ? 1 : 0);
  }

  function QrSegment(mode, numChars, data) {
    this.mode = mode;
    this.numChars = numChars;
    this.data = data;
  }

  QrSegment.Mode = {
    BYTE: {
      modeBits: 4,
      numCharCountBits: function (ver) { return ver < 10 ? 8 : 16; }
    }
  };

  QrSegment.makeSegments = function (text) {
    const bytes = [];
    const s = String(text == null ? '' : text);
    for (let i = 0; i < s.length; i++) {
      const c = s.charCodeAt(i);
      if (c < 0x80) {
        bytes.push(c);
      } else if (c < 0x800) {
        bytes.push(0xC0 | (c >>> 6));
        bytes.push(0x80 | (c & 0x3F));
      } else {
        bytes.push(0xE0 | (c >>> 12));
        bytes.push(0x80 | ((c >>> 6) & 0x3F));
        bytes.push(0x80 | (c & 0x3F));
      }
    }
    const bb = [];
    for (const b of bytes) appendBits(b, 8, bb);
    return [new QrSegment(QrSegment.Mode.BYTE, bytes.length, bb)];
  };

  QrSegment.getTotalBits = function (segs, version) {
    let sum = 0;
    for (const seg of segs) {
      const ccbits = seg.mode.numCharCountBits(version);
      if (seg.numChars >= (1 << ccbits)) return null;
      sum += 4 + ccbits + seg.data.length;
    }
    return sum;
  };

  function ReedSolomonGenerator(degree) {
    if (degree < 1 || degree > 255) throw new RangeError('degree');
    const poly = [];
    for (let i = 0; i < degree - 1; i++) poly.push(0);
    poly.push(1);
    let root = 1;
    for (let i = 0; i < degree; i++) {
      for (let j = 0; j < poly.length; j++) {
        poly[j] = multiply(poly[j], root);
        if (j + 1 < poly.length) poly[j] ^= poly[j + 1];
      }
      root = multiply(root, 0x02);
    }
    this.coefficients = poly;
  }

  ReedSolomonGenerator.prototype.getRemainder = function (data) {
    const result = [];
    for (let i = 0; i < this.coefficients.length; i++) result.push(0);
    for (const b of data) {
      const factor = b ^ result.shift();
      result.push(0);
      for (let i = 0; i < result.length; i++) result[i] ^= multiply(this.coefficients[i], factor);
    }
    return result;
  };

  function multiply(x, y) {
    let z = 0;
    for (let i = 7; i >= 0; i--) {
      z = (z << 1) ^ (((z >>> 7) & 1) * 0x11D);
      z ^= ((y >>> i) & 1) * x;
    }
    return z;
  }

  QrCode.ECC_CODEWORDS_PER_BLOCK = [
    [0, 7, 10, 15, 20, 26, 18, 20, 24, 30, 18, 20, 24, 26, 30, 22, 24, 28, 30, 28, 28, 28, 28, 30, 30, 26, 28, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30],
    [0, 10, 16, 26, 18, 24, 16, 18, 22, 22, 26, 30, 22, 22, 24, 24, 28, 28, 26, 26, 26, 26, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28],
    [0, 13, 22, 18, 26, 18, 24, 18, 22, 20, 24, 28, 26, 24, 20, 30, 24, 28, 28, 26, 30, 28, 30, 30, 30, 30, 28, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30],
    [0, 17, 28, 22, 16, 22, 28, 26, 26, 24, 28, 24, 28, 22, 24, 24, 30, 28, 28, 26, 28, 30, 24, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30]
  ];
  QrCode.NUM_ERROR_CORRECTION_BLOCKS = [
    [0, 1, 1, 1, 1, 1, 2, 2, 2, 2, 4, 4, 4, 4, 4, 6, 6, 6, 6, 7, 8, 8, 9, 9, 10, 12, 12, 12, 13, 14, 15, 16, 17, 18, 19, 19, 20, 21, 22, 24, 25],
    [0, 1, 1, 1, 2, 2, 4, 4, 4, 5, 5, 5, 8, 9, 9, 10, 10, 11, 13, 14, 16, 17, 17, 18, 20, 21, 23, 25, 26, 28, 29, 31, 33, 35, 37, 38, 40, 43, 45, 47, 49],
    [0, 1, 1, 2, 2, 4, 4, 6, 6, 8, 8, 8, 10, 12, 16, 12, 17, 16, 18, 21, 20, 23, 23, 25, 27, 29, 34, 34, 35, 38, 40, 43, 45, 48, 51, 53, 56, 59, 62, 65, 68],
    [0, 1, 1, 2, 4, 4, 4, 5, 6, 8, 8, 11, 11, 16, 16, 18, 16, 19, 21, 25, 25, 25, 34, 30, 32, 35, 37, 40, 42, 45, 48, 51, 54, 57, 60, 63, 66, 70, 74, 77, 81]
  ];

  window.qrcodegen = { QrCode };
})();

