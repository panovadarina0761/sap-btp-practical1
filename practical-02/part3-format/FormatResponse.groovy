import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonOutput
import groovy.xml.XmlUtil
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import org.w3c.dom.Node

def Message processData(Message message) {
    def body = message.getBody(String) ?: ""
    def format = (message.getHeader("format", String) ?: message.getProperty("format") ?: "").toString().trim().toLowerCase()

    if (format == "json") {
        def root = parseXml(body)
        def result = [(nameOf(root)): toValue(root)]
        message.setBody(JsonOutput.prettyPrint(JsonOutput.toJson(result)))
        message.setHeader("Content-Type", "application/json; charset=UTF-8")
    } else {
        message.setBody(XmlUtil.serialize(body).replaceFirst(/\?>\s*</, "?>\n<"))
        message.setHeader("Content-Type", "application/xml; charset=UTF-8")
    }
    return message
}

def parseXml(String xml) {
    def factory = DocumentBuilderFactory.newInstance()
    factory.setNamespaceAware(true)
    return factory.newDocumentBuilder().parse(new ByteArrayInputStream(xml.getBytes("UTF-8"))).documentElement
}

def nameOf(Node node) {
    return node.localName ?: node.nodeName
}

def toValue(Element element) {
    def nodes = element.childNodes
    def children = (0..<nodes.length).collect { nodes.item(it) }.findAll { it.nodeType == Node.ELEMENT_NODE }
    if (!children) {
        return element.textContent?.trim()
    }
    def map = [:]
    children.each { child ->
        def key = nameOf(child)
        def value = toValue(child)
        if (map.containsKey(key)) {
            if (!(map[key] instanceof List)) {
                map[key] = [map[key]]
            }
            map[key] << value
        } else {
            map[key] = value
        }
    }
    return map
}
