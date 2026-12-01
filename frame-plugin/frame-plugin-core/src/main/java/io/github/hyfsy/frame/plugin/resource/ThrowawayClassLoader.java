
package io.github.hyfsy.frame.plugin.resource;

import java.net.URL;
import java.net.URLClassLoader;

class ThrowawayClassLoader extends URLClassLoader {
    public ThrowawayClassLoader(URL... urls) {
        super(urls, null);
    }
}
