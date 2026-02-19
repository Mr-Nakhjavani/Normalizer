import json
from typing import Any, Iterable, List, Tuple
def json_to_llm_text(
    data: Any,
    *,
    style: str = "kv",                 # "kv" (path: value lines) or "sentences"
    path_sep: str = ": ",             # separator for nested paths
    pair_sep: str = ": ",             # used for "sentences" style to join pairs
    list_mode: str = "inline",         # "inline" | "indexed" | "join"
    join_delim: str = "، ",            # Persian-friendly delimiter for lists
    max_list_inline: int = 8,          # switch to indexed if list is longer
    drop_keys: Iterable[str] = (),     # case-insensitive keys to drop anywhere
    keep_keys: Iterable[str] = (),     # if non-empty, keep ONLY these keys
    normalize_whitespace: bool = True, # collapse excessive spaces/newlines
    max_chars: int = None              # trim final output if set
) -> str:
    """
    Convert a JSON-like input (str/dict/list) into a compact, LLM-friendly string.

    - Removes structural noise; preserves semantics via path labels.
    - Works well for Persian text (ensure_ascii=False when compacting fallbacks).
    - `style="kv"`: multiline "path: value"
    `style="sentences"`: single paragraph joined by pair_sep
    """

    # -------- 1) Parse if string --------
    obj = data
    if isinstance(data, str):
        s = data.strip()
        try:
            obj = json.loads(s)
        except Exception:
            # Not valid JSON → just return normalized text
            return _normalize_text(s) if normalize_whitespace else s

    # -------- 2) Flatten to (path, value) pairs --------
    pairs = _flatten_json(
        obj,
        sep=path_sep,
        list_mode=list_mode,
        join_delim=join_delim,
        max_list_inline=max_list_inline,
        drop_keys=drop_keys,
        keep_keys=keep_keys,
    )

    # -------- 3) Render --------
    if style == "sentences":
        # Join as a single paragraph for models that prefer compact context
        text = pair_sep.join(f"{k}: {v}" for k, v in pairs if v)
    else:  # "kv"
        text = "\n".join(f"{k}: {v}" for k, v in pairs if v)

    if normalize_whitespace:
        text = _normalize_text(text)

    if max_chars is not None and len(text) > max_chars:
        text = text[:max_chars].rstrip() + "…"

    return text


# ===================== helpers =====================

def _flatten_json(
    obj: Any,
    *,
    sep: str,
    list_mode: str,
    join_delim: str,
    max_list_inline: int,
    drop_keys: Iterable[str],
    keep_keys: Iterable[str],
) -> List[Tuple[str, str]]:
    norm = lambda s: str(s).strip().lower()
    drop = {norm(k) for k in drop_keys}
    keep = {norm(k) for k in keep_keys}

    def allowed(k: str) -> bool:
        nk = norm(k)
        if keep and nk not in keep:
            return False
        if nk in drop:
            return False
        return True

    out: List[Tuple[str, str]] = []

    def _prim_to_text(v: Any) -> str:
        if v is None:
            return ""
        if isinstance(v, (str, int, float, bool)):
            return str(v)
        # Fallback: compact JSON (no ASCII forcing)
        try:
            return json.dumps(v, ensure_ascii=False, separators=(",", ":"))
        except Exception:
            return str(v)

    def _walk(x: Any, path: str):
        if isinstance(x, dict):
            for k, v in x.items():
                if not allowed(str(k)):
                    continue
                new_path = f"{path}{sep}{k}" if path else str(k)
                _walk(v, new_path)
        elif isinstance(x, list):
            if list_mode == "indexed" or (list_mode == "inline" and len(x) > max_list_inline):
                for i, v in enumerate(x):
                    _walk(v, f"{path}[{i}]")
            else:
                vals = [_prim_to_text(v) for v in x]
                joined = join_delim.join([s for s in vals if s])
                if joined:
                    out.append((path, joined))
        else:
            out.append((path, _prim_to_text(x)))

    _walk(obj, "")
    # Deduplicate & drop empty paths
    seen = set()
    uniq: List[Tuple[str, str]] = []
    for k, v in out:
        if not k:
            continue
        key = (k, v)
        if key not in seen:
            seen.add(key)
            uniq.append((k, v))
    return uniq


def _normalize_text(s: str) -> str:
    # Collapse weird whitespace/newlines, keep Persian chars intact.
    s = s.replace("\r", "")
    # Replace runs of whitespace with single spaces, but preserve newlines in kv mode
    lines = [ln.strip() for ln in s.split("\n")]
    lines = [(" ".join(ln.split())) for ln in lines if ln]
    return "\n".join(lines)
