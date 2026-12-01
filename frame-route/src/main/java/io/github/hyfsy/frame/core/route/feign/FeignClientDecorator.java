
package io.github.hyfsy.frame.core.route.feign;

import feign.Client;

public interface FeignClientDecorator {
    Client decorate(Client delegate);
}
