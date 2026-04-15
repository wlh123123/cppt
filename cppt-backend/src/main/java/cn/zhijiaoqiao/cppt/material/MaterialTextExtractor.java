package cn.zhijiaoqiao.cppt.material;

import cn.zhijiaoqiao.cppt.exception.BusinessException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;

/**
 * 文本抽取器（阶段 C）：
 * - 支持 PDF / docx / pptx 的基础抽取
 * - 解析失败时抛业务异常，调用方可将该素材标记为 failed 并跳过
 *
 * 注意：这里不引入 OCR；图片解析可后置。
 */
@Component
public class MaterialTextExtractor {
  public String extract(String mime, InputStream in) {
    String m = mime == null ? "" : mime.trim().toLowerCase();
    try {
      if (m.contains("pdf")) return extractPdf(in);
      if (m.contains("word") || m.contains("docx")) return extractDocx(in);
      if (m.contains("presentation") || m.contains("pptx")) return extractPptx(in);
      throw new BusinessException(40060, "暂不支持该文件类型解析：" + mime);
    } catch (BusinessException e) {
      throw e;
    } catch (Exception e) {
      throw new BusinessException(40061, "解析失败：" + (e.getMessage() == null ? "" : e.getMessage()));
    }
  }

  private String extractPdf(InputStream in) throws Exception {
    try (PDDocument doc = PDDocument.load(in)) {
      PDFTextStripper stripper = new PDFTextStripper();
      return normalize(stripper.getText(doc));
    }
  }

  private String extractDocx(InputStream in) throws Exception {
    try (XWPFDocument doc = new XWPFDocument(in)) {
      List<String> lines = new ArrayList<>();
      for (XWPFParagraph p : doc.getParagraphs()) {
        if (p == null) continue;
        String t = p.getText();
        if (t != null && !t.trim().isEmpty()) lines.add(t.trim());
      }
      return normalize(String.join("\n", lines));
    }
  }

  private String extractPptx(InputStream in) throws Exception {
    try (XMLSlideShow ppt = new XMLSlideShow(in)) {
      List<String> lines = new ArrayList<>();
      for (XSLFSlide slide : ppt.getSlides()) {
        if (slide == null) continue;
        for (XSLFShape shape : slide.getShapes()) {
          if (shape instanceof XSLFTextShape) {
            String t = ((XSLFTextShape) shape).getText();
            if (t != null && !t.trim().isEmpty()) lines.add(t.trim());
          }
        }
      }
      return normalize(String.join("\n", lines));
    }
  }

  private String normalize(String s) {
    String raw = s == null ? "" : s;
    return raw.replaceAll("\\s+", " ").trim();
  }
}

