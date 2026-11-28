"""Mantiene los enlaces al codigo fuera de docs navegables en la web generada."""

from pathlib import Path
import re
from urllib.parse import quote, urlsplit, urlunsplit


def on_page_markdown(markdown, page, config, **kwargs):
    docs_root = Path(config["docs_dir"]).resolve()
    repo_root = Path(config.config_file_path).resolve().parent
    source_dir = Path(page.file.abs_src_path).parent
    repo_url = config["repo_url"].rstrip("/")
    branch = quote(config["extra"]["source_branch"], safe="")

    def rewrite(match):
        link = urlsplit(match[2])
        if link.scheme or link.netloc or not link.path.startswith("../"):
            return match[0]
        target = (source_dir / link.path).resolve()
        if target.is_relative_to(docs_root) or not target.is_relative_to(repo_root):
            return match[0]
        relative_path = target.relative_to(repo_root).as_posix()
        kind = "blob" if target.suffix or target.name == "Dockerfile" else "tree"
        url = f"{repo_url}/{kind}/{branch}/{quote(relative_path, safe='/')}"
        url = urlunsplit((*urlsplit(url)[:3], link.query, link.fragment))
        return f"{match[1]}{url})"

    return re.sub(r"(!?\[[^\]]*\]\()([^\s)]+)\)", rewrite, markdown)
