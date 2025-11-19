package com.example.consumer.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * WebsiteMessage - represents a website information message received from RabbitMQ.
 *
 * This model contains:
 * - name: The name of the website
 * - url: The URL of the website
 *
 * Example JSON:
 * {
 *   "name": "Google",
 *   "url": "https://www.google.com"
 * }
 */
public class WebsiteMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    @JsonProperty("name")
    private String name;

    @JsonProperty("url")
    private String url;

    public WebsiteMessage() {
    }

    public WebsiteMessage(String name, String url) {
        this.name = name;
        this.url = url;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    @Override
    public String toString() {
        return "WebsiteMessage{" +
                "name='" + name + '\'' +
                ", url='" + url + '\'' +
                '}';
    }
}
