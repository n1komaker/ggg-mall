# -*- coding: utf-8 -*-
"""修复 IDEA 无法识别 Maven 多模块：补齐 .iml 与 .idea 配置。"""
from pathlib import Path

root = Path(r"E:/mall-project/ggg-mall-master")
project_root = Path(r"E:/mall-project")

# folder_name -> iml stem (artifactId)
modules = [
    (".", "ggg-mall"),
    ("mall-commons", "mall-commons"),
    ("mall-gateway", "mall-gateway"),
    ("mall-product", "mall-product"),
    ("mall-coupon", "mall-coupon"),
    ("mall-member", "mall-member"),
    ("mall-order", "mall-order"),
    ("mall-ware", "mall-ware"),
    ("mall-third-party", "mall-third-party"),
    ("mall-search", "mall-search"),
    ("mall-auth_server", "mall-auth-server"),
    ("mall-cart", "mall-cart"),
    ("mall-seckill", "mall-seckill"),
    ("renren-fast-master", "renren-fast"),
    ("renren-generator-master", "renren-generator"),
]

IML_AGG = """<?xml version="1.0" encoding="UTF-8"?>
<module org.jetbrains.idea.maven.project.MavenProjectsManager.isMavenModule="true" type="JAVA_MODULE" version="4">
  <component name="NewModuleRootManager" LANGUAGE_LEVEL="JDK_1_8">
    <output url="file://$MODULE_DIR$/target/classes" />
    <output-test url="file://$MODULE_DIR$/target/test-classes" />
    <content url="file://$MODULE_DIR$">
      <excludeFolder url="file://$MODULE_DIR$/target" />
    </content>
    <orderEntry type="inheritedJdk" />
    <orderEntry type="sourceFolder" forTests="false" />
  </component>
</module>
"""

IML_JAVA = """<?xml version="1.0" encoding="UTF-8"?>
<module org.jetbrains.idea.maven.project.MavenProjectsManager.isMavenModule="true" type="JAVA_MODULE" version="4">
  <component name="NewModuleRootManager" LANGUAGE_LEVEL="JDK_1_8">
    <output url="file://$MODULE_DIR$/target/classes" />
    <output-test url="file://$MODULE_DIR$/target/test-classes" />
    <content url="file://$MODULE_DIR$">
      <sourceFolder url="file://$MODULE_DIR$/src/main/java" isTestSource="false" />
      <sourceFolder url="file://$MODULE_DIR$/src/main/resources" type="java-resource" />
      <sourceFolder url="file://$MODULE_DIR$/src/test/java" isTestSource="true" />
      <excludeFolder url="file://$MODULE_DIR$/target" />
    </content>
    <orderEntry type="inheritedJdk" />
    <orderEntry type="sourceFolder" forTests="false" />
  </component>
</module>
"""


def write_modules_xml(base: Path, prefix: str) -> None:
    lines = [
        '<?xml version="1.0" encoding="UTF-8"?>',
        '<project version="4">',
        '  <component name="ProjectModuleManager">',
        "    <modules>",
    ]
    for folder, iml_name in modules:
        if folder == ".":
            rel = f"{prefix}{iml_name}.iml" if prefix else f"{iml_name}.iml"
        else:
            rel = f"{prefix}{folder}/{iml_name}.iml" if prefix else f"{folder}/{iml_name}.iml"
        lines.append(
            f'      <module fileurl="file://$PROJECT_DIR$/{rel}" filepath="$PROJECT_DIR$/{rel}" />'
        )
    lines += ["    </modules>", "  </component>", "</project>", ""]
    (base / "modules.xml").write_text("\n".join(lines), encoding="utf-8")


def write_misc(base: Path, pom_rel: str) -> None:
    misc = f"""<?xml version="1.0" encoding="UTF-8"?>
<project version="4">
  <component name="ExternalStorageConfigurationManager" enabled="true" />
  <component name="MavenProjectsManager">
    <option name="originalFiles">
      <list>
        <option value="$PROJECT_DIR$/{pom_rel}" />
      </list>
    </option>
  </component>
  <component name="ProjectRootManager" version="2" languageLevel="JDK_1_8" default="true" project-jdk-name="1.8" project-jdk-type="JavaSDK">
    <output url="file://$PROJECT_DIR$/out" />
  </component>
</project>
"""
    (base / "misc.xml").write_text(misc, encoding="utf-8")


def write_compiler(base: Path) -> None:
    mod_names = [m[1] for m in modules if m[0] != "."]
    ap = "\n".join([f'        <module name="{n}" />' for n in mod_names])
    opts = "\n".join([f'      <module name="{n}" options="-parameters" />' for n in mod_names])
    compiler = f"""<?xml version="1.0" encoding="UTF-8"?>
<project version="4">
  <component name="CompilerConfiguration">
    <annotationProcessing>
      <profile name="Maven default annotation processors profile" enabled="true">
        <sourceOutputDir name="target/generated-sources/annotations" />
        <sourceTestOutputDir name="target/generated-test-sources/test-annotations" />
        <outputRelativeToContentRoot value="true" />
{ap}
      </profile>
    </annotationProcessing>
  </component>
  <component name="JavacSettings">
    <option name="ADDITIONAL_OPTIONS_OVERRIDE">
{opts}
    </option>
  </component>
</project>
"""
    (base / "compiler.xml").write_text(compiler, encoding="utf-8")


def main() -> None:
    for folder, iml_name in modules:
        mod_dir = root if folder == "." else root / folder
        if not mod_dir.exists():
            print("MISSING", folder)
            continue
        content = IML_AGG if folder == "." else IML_JAVA
        # 仅当测试目录存在时保留 test source，否则去掉避免 IDEA 警告
        if folder != "." and not (mod_dir / "src/test/java").exists():
            content = content.replace(
                '      <sourceFolder url="file://$MODULE_DIR$/src/test/java" isTestSource="true" />\n',
                "",
            )
        if folder != "." and not (mod_dir / "src/main/resources").exists():
            content = content.replace(
                '      <sourceFolder url="file://$MODULE_DIR$/src/main/resources" type="java-resource" />\n',
                "",
            )
        (mod_dir / f"{iml_name}.iml").write_text(content, encoding="utf-8")
        print("iml", folder, iml_name)

    # 外层 mall-project IDEA
    write_modules_xml(project_root / ".idea", "ggg-mall-master/")
    write_misc(project_root / ".idea", "ggg-mall-master/pom.xml")
    write_compiler(project_root / ".idea")

    # 独立打开 ggg-mall-master
    idea = root / ".idea"
    idea.mkdir(exist_ok=True)
    write_modules_xml(idea, "")
    write_misc(idea, "pom.xml")
    write_compiler(idea)
    (idea / "encodings.xml").write_text(
        """<?xml version="1.0" encoding="UTF-8"?>
<project version="4">
  <component name="Encoding" native2AsciiForPropertiesFiles="true" defaultCharsetForPropertiesFiles="UTF-8">
    <file url="PROJECT" charset="UTF-8" />
  </component>
</project>
""",
        encoding="utf-8",
    )
    print("DONE")


if __name__ == "__main__":
    main()
