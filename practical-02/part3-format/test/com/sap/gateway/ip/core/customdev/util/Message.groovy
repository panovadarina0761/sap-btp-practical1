package com.sap.gateway.ip.core.customdev.util

class Message {
    Object body
    Map<String, Object> headers = [:]
    Map<String, Object> properties = [:]

    def <T> T getBody(Class<T> type) {
        return body == null ? null : type.cast(body.toString())
    }

    void setBody(Object value) {
        body = value
    }

    def <T> T getHeader(String name, Class<T> type) {
        def value = headers[name]
        return value == null ? null : type.cast(value.toString())
    }

    void setHeader(String name, Object value) {
        headers[name] = value
    }

    Object getProperty(String name) {
        return properties[name]
    }

    void setProperty(String name, Object value) {
        properties[name] = value
    }
}
