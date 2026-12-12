/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Copyright (c) [2025-2099] Martin (goudingcheng@gmail.com)
 */
package com.github.paohaijiao.function;

/**
 * Converts a raw value into a target type.
 *
 * @param <T> target type
 */
@FunctionalInterface
public interface JValueConvertFunction<T> {

    /**
     * Converts the given value. Implementations may return null when conversion is not possible.
     */
    T convert(Object value);

    /**
     * Converts the value with a fallback, never throwing for null values or runtime errors.
     */
    default T convertOrDefault(Object value, T defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            T converted = convert(value);
            return converted != null ? converted : defaultValue;
        } catch (RuntimeException e) {
            return defaultValue;
        }
    }
}
