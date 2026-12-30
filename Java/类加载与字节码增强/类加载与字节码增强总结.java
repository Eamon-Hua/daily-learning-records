//类加载与字节码增强练习：自定义 ClassLoader 与双亲委派路径验证
//2026.12.25

import java.nio.file.*;
import java.io.IOException;

public class 类加载与字节码增强总结 {
	static class DirClassLoader extends ClassLoader {
		final Path base;
		DirClassLoader(Path base, ClassLoader parent) {
			super(parent);
			this.base = base;
		}
		@Override
		protected Class<?> findClass(String name) throws ClassNotFoundException {
			Path file = base.resolve(name.replace('.', '/') + ".class");
			try {
				byte[] bytes = Files.readAllBytes(file);
				return defineClass(name, bytes, 0, bytes.length);
			} catch (IOException e) {
				throw new ClassNotFoundException(name, e);
			}
		}
	}

	public static void main(String[] args) throws Exception {
		String outDir = System.getProperty("java.class.path");
		ClassLoader custom = new DirClassLoader(Paths.get(outDir), 类加载与字节码增强总结.class.getClassLoader());

		Class<?> core = custom.loadClass("java.lang.String");
		System.out.println("java.lang.String 加载器=" + core.getClassLoader() + "（null 表示引导加载器，双亲委派命中）");

		Class<?> local = custom.loadClass("类加载与字节码增强总结");
		System.out.println("本地类加载器=" + local.getClassLoader().getClass().getSimpleName());
		System.out.println("本地类通过双亲委派复用=" + (local == 类加载与字节码增强总结.class));
		System.out.println("自定义 findClass 触发条件=父加载器均无法加载时");
	}
}
