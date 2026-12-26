/// Colors, as types that you can't mix up. The number 128 can be a step on a screen, or a part of the light, and those are
/// not the same. So a screen color is an [jquanta.maths.color.Rgb], and light is a [jquanta.maths.color.LinearRgb].
///
/// Every type has the method `of` to make it from another one, and a method such as `toRgb` to go back.
/// [jquanta.maths.color.SimplePicture] shows the colors in a window. The exercises about color explain where the formulas
/// come from.
package jquanta.maths.color;
