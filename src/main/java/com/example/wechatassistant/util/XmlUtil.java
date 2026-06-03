package com.example.wechatassistant.util;

import com.example.wechatassistant.dto.WxInboundMessage;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public final class XmlUtil {

    private XmlUtil() {
    }

    public static WxInboundMessage parseInboundMessage(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            secure(factory);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
            Element root = document.getDocumentElement();
            WxInboundMessage message = new WxInboundMessage();
            message.setToUserName(getText(root, "ToUserName"));
            message.setFromUserName(getText(root, "FromUserName"));
            String createTime = getText(root, "CreateTime");
            if (createTime != null && createTime.length() > 0) {
                message.setCreateTime(Long.valueOf(createTime));
            }
            message.setMsgType(getText(root, "MsgType"));
            message.setContent(getText(root, "Content"));
            message.setMsgId(getText(root, "MsgId"));
            message.setEvent(getText(root, "Event"));
            message.setEventKey(getText(root, "EventKey"));
            return message;
        } catch (Exception ex) {
            throw new IllegalStateException("解析微信消息XML失败", ex);
        }
    }

    public static String buildTextResponse(String toUserName, String fromUserName, String content) {
        long now = System.currentTimeMillis() / 1000;
        StringBuilder xml = new StringBuilder();
        xml.append("<xml>");
        xml.append("<ToUserName><![CDATA[").append(toUserName).append("]]></ToUserName>");
        xml.append("<FromUserName><![CDATA[").append(fromUserName).append("]]></FromUserName>");
        xml.append("<CreateTime>").append(now).append("</CreateTime>");
        xml.append("<MsgType><![CDATA[text]]></MsgType>");
        xml.append("<Content><![CDATA[").append(content == null ? "" : content).append("]]></Content>");
        xml.append("</xml>");
        return xml.toString();
    }

    private static String getText(Element root, String tagName) {
        NodeList nodes = root.getElementsByTagName(tagName);
        if (nodes == null || nodes.getLength() == 0) {
            return null;
        }
        return nodes.item(0).getTextContent();
    }

    private static void secure(DocumentBuilderFactory factory) throws Exception {
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
    }
}
