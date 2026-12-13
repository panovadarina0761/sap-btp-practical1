import com.sap.gateway.ip.core.customdev.util.Message

def baseDir = new File(getClass().protectionDomain.codeSource.location.toURI()).parentFile
def script = new GroovyShell(this.class.classLoader).parse(new File(baseDir.parentFile, "FormatResponse.groovy"))
def odataResponse = new File(baseDir, "odata-response.xml").getText("UTF-8")

def cases = [
    [name: "format = json", format: "json", expectType: "application/json"],
    [name: "format = JSON", format: "JSON", expectType: "application/json"],
    [name: "format = xml", format: "xml", expectType: "application/xml"],
    [name: "format = csv", format: "csv", expectType: "application/xml"],
    [name: "format missing", format: null, expectType: "application/xml"]
]

def failed = 0
cases.each { c ->
    def message = new Message(body: odataResponse)
    if (c.format != null) {
        message.setHeader("format", c.format)
    }
    script.processData(message)
    def type = message.getHeader("Content-Type", String)
    def body = message.getBody(String)
    def ok = type.startsWith(c.expectType) && body.contains("HT-2000") && body.contains("\n")
    if (!ok) {
        failed++
    }
    println "=== ${c.name} -> ${type} ${ok ? 'OK' : 'FAIL'}"
    println body
}

println "\n${cases.size() - failed}/${cases.size()} tests passed"
System.exit(failed ? 1 : 0)
