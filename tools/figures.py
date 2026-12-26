"""Draws the figures of docs/images, in English and Portuguese. Usage: python3 tools/figures.py"""
import json
import pathlib
from html import escape

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT = ROOT / "docs" / "images"
INK, MUTED, LINE, CELL = "#1c1c1a", "#66665f", "#c9c9c2", "#ecece7"
BLUE, GREEN, AMBER, RED = "#9cc7f2", "#a5dfb4", "#f6cf85", "#f2aeb4"


def svg(height, title, body):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 720 {height}" width="720" height="{height}" '
            f'font-family="system-ui,sans-serif" font-size="14" fill="{INK}" role="img">\n<title>{escape(title)}</title>\n'
            f'<rect width="720" height="{height}" fill="#fff"/>\n'
            f'<defs><marker id="a" viewBox="0 0 8 8" refX="7" refY="4" markerWidth="7" markerHeight="7" orient="auto">'
            f'<path d="M0 0 8 4 0 8z" fill="{MUTED}"/></marker></defs>\n{body}</svg>\n')


def box(x, y, w, h, text, fill=CELL):
    return (f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="6" fill="{fill}"/>'
            f'<text x="{x + w / 2}" y="{y + h / 2 + 5}" text-anchor="middle">{escape(text)}</text>\n')


def text(x, y, value, color=INK, anchor="start", size=14):
    return f'<text x="{x}" y="{y}" fill="{color}" text-anchor="{anchor}" font-size="{size}">{escape(value)}</text>\n'


def arrow(x1, y1, x2, y2):
    return f'<line x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}" stroke="{MUTED}" marker-end="url(#a)"/>\n'


def shared_memory(t):
    body = text(20, 28, t("One process: threads share its memory", "Um processo: as threads compartilham a memória"), size=17)
    body += f'<rect x="20" y="45" width="680" height="215" rx="10" fill="none" stroke="{LINE}"/>\n'
    for i, color in enumerate([BLUE, GREEN, AMBER, RED]):
        x = 60 + i * 165
        body += box(x, 65, 105, 40, f"thread {i}", color) + arrow(x + 52, 105, 360 + (i - 1.5) * 40, 148)
    body += box(285, 150, 150, 40, t("lock: one at a time", "lock: uma por vez"))
    body += arrow(360, 190, 360, 210)
    for i, value in enumerate(["42", "7", "93", "15", "8"]):
        x = 200 + i * 70
        body += box(x, 213, 45, 30, value) + (arrow(x + 45, 228, x + 69, 228) if i < 4 else "")
    body += text(180, 233, t("list", "lista"), MUTED, "end")
    return svg(275, t("Threads sharing a linked list guarded by a lock", "Threads compartilhando uma lista protegida por lock"), body)


def race_condition(t):
    body = text(20, 28, t("Race condition: a number is lost without the lock", "Condição de corrida: sem lock, um número se perde"), size=17)
    body += text(190, 60, "thread A", anchor="middle") + text(420, 60, "thread B", anchor="middle") + text(620, 60, t("list", "lista"), anchor="middle")
    steps = [
        (t("reads the head [7]", "lê o início [7]"), None, "7"),
        (None, t("reads the head [7]", "lê o início [7]"), "7"),
        (t("writes 1 → 7", "grava 1 → 7"), None, "1 → 7"),
        (None, t("writes 2 → 7", "grava 2 → 7"), "2 → 7"),
    ]
    for i, (a, b, state) in enumerate(steps):
        y = 75 + i * 45
        body += text(30, y + 22, str(i + 1), MUTED)
        if a:
            body += box(90, y, 200, 34, a, BLUE)
        if b:
            body += box(320, y, 200, 34, b, GREEN)
        body += box(560, y, 120, 34, state, RED if i == 3 else CELL)
    body += text(360, 275, t("The number 1 is no longer in the list.", "O número 1 não está mais na lista."), MUTED, "middle")
    return svg(295, t("Two threads overwrite the head of the list", "Duas threads sobrescrevem o início da lista"), body)


def fork_join(t):
    body = text(20, 28, t("Fork/join: split, sort in parallel, merge", "Fork/join: dividir, ordenar em paralelo e intercalar"), size=17)
    body += box(210, 45, 300, 32, t("whole list", "lista inteira"))
    for x in (60, 390):
        body += arrow(360, 77, x + 135, 98) + box(x, 100, 270, 32, t("half", "metade"))
    for i, color in enumerate([BLUE, GREEN, AMBER, RED]):
        x = 40 + i * 165
        body += arrow(195 if i < 2 else 525, 132, x + 72, 153) + box(x, 155, 145, 32, f"thread {i}: " + t("sort", "ordena"), color)
    for x, center in ((60, 112), (390, 442)):
        body += arrow(center, 187, x + 135, 213) + arrow(center + 165, 187, x + 135, 213)
        body += box(x, 215, 270, 32, t("merge (join)", "intercala (join)"))
        body += arrow(x + 135, 247, 360, 273)
    body += text(30, 299, t("last merge", "última"), MUTED)
    for i, color in enumerate([BLUE, GREEN, AMBER, RED]):
        body += box(150 + i * 120, 275, 115, 36, t("range", "faixa") + f" {i + 1}", color)
    body += text(360, 335, t("The last merge is also divided, by ranges of values.", "A última intercalação também é dividida, por faixas de valores."), MUTED, "middle")
    return svg(350, t("The list is split, sorted by four threads and merged", "A lista é dividida, ordenada por quatro threads e intercalada"), body)


def speedup(t):
    data = json.loads((ROOT / "src/main/resources/demo/benchmark.json").read_text())
    rows = data["sizes"]["1000000"]
    top = max(r["millis"] for r in rows)
    body = text(20, 28, t("1,000,000 numbers: milliseconds by thread count", "1.000.000 de números: milissegundos por número de threads"), size=17)
    for i, r in enumerate(rows):
        x = 40 + i * 60
        for j, (key, color) in enumerate((("millis", "#2563a8"), ("arrayMillis", "#a3a39c"))):
            h = r[key] / top * 190
            body += f'<rect x="{x + j * 22}" y="{260 - h:.1f}" width="20" height="{h:.1f}" rx="3" fill="{color}"/>\n'
            body += text(x + j * 22 + 10, 254 - h - (12 if j else 0), f"{r[key]:.0f}", MUTED, "middle", 11)
        body += text(x + 21, 280, str(r["threads"]), anchor="middle")
    body += f'<rect x="40" y="297" width="14" height="14" fill="#2563a8"/>' + text(60, 309, t("linked list", "lista encadeada"))
    body += f'<rect x="200" y="297" width="14" height="14" fill="#a3a39c"/>' + text(220, 309, t("array (copy, sort, copy back)", "array (copiar, ordenar, devolver)"))
    body += text(690, 309, t(f'{data["cores"]} cores', f'{data["cores"]} núcleos'), MUTED, "end")
    return svg(325, t("Time falls up to the number of cores; the array is faster", "O tempo cai até o número de núcleos; o array é mais rápido"), body)


def producer_consumer(t):
    body = text(20, 28, t("Producer and consumer with a bounded queue", "Produtor e consumidor com fila limitada"), size=17)
    for i, color in enumerate([BLUE, GREEN, AMBER]):
        y = 55 + i * 50
        body += box(30, y, 130, 34, t("reader", "leitor") + f" {i}", color) + arrow(160, y + 17, 218, 122)
    for i, value in enumerate(["42", "7", "93", "15", ""]):
        body += box(222 + i * 50, 106, 45, 34, value)
    body += text(345, 165, t("queue: put blocks when full", "fila: put bloqueia quando cheia"), MUTED, "middle")
    body += text(345, 185, t("take blocks when empty", "take bloqueia quando vazia"), MUTED, "middle")
    body += arrow(470, 123, 505, 123) + box(510, 106, 90, 34, t("consumer", "consumidor"), RED)
    body += arrow(600, 123, 630, 123) + box(635, 106, 60, 34, t("list", "lista"))
    return svg(215, t("Readers put numbers in a queue that one consumer empties", "Leitores põem números em uma fila que um consumidor esvazia"), body)


def flow(t):
    body = text(20, 28, t("From the files to the sorted output", "Dos arquivos à saída ordenada"), size=17)
    for i in range(4):
        y = 52 + i * 42
        name = f"arquivo{i}.txt" if i < 3 else "arquivo9.txt"
        body += box(20, y, 110, 30, name) + arrow(130, y + 15, 158, y + 15)
        body += box(160, y, 90, 30, f"thread {i if i < 3 else 9}", [BLUE, GREEN, AMBER, RED][i]) + arrow(250, y + 15, 296, 130)
    body += text(75, 172, "⋮", MUTED, "middle")
    body += box(300, 110, t(110, 130), 40, t("linked list", "lista encadeada"))
    end = t(410, 430)
    body += arrow(end, 130, 462, 130) + box(465, 110, 110, 40, t("parallel sort", "ordenação"))
    body += arrow(575, 130, 597, 130) + box(600, 110, 100, 40, "output.txt")
    body += text(205, 240, t("1. read, under a lock", "1. leitura, com lock"), MUTED, "middle")
    body += text(520, 240, t("2. sort (timed)", "2. ordenação (cronometrada)"), MUTED, "middle")
    body += text(650, 175, t("3. write", "3. escrita"), MUTED, "middle")
    return svg(260, t("Ten threads fill a list, which is sorted and written", "Dez threads preenchem uma lista, que é ordenada e gravada"), body)


def parallel_merge(t):
    body = text(20, 28, t("Parallel merge: cut both lists at the same values", "Intercalação paralela: cortar as duas listas nos mesmos valores"), size=17)
    colors = [BLUE, GREEN, AMBER]
    for y, name, ranges in ((60, "A", ["2  8  11", "25  31", "47  60  72"]), (110, "B", ["5  9", "19  22  38", "41  90"])):
        body += text(35, y + 22, name, MUTED)
        for i, values in enumerate(ranges):
            body += box(60 + i * 215, y, 200, 34, values, colors[i])
    for x in (267, 482):
        body += f'<line x1="{x}" y1="48" x2="{x}" y2="156" stroke="{MUTED}" stroke-dasharray="5 4"/>\n'
    body += text(267, 172, t("cut at 20", "corte em 20"), MUTED, "middle") + text(482, 172, t("cut at 40", "corte em 40"), MUTED, "middle")
    for i, values in enumerate(["2  5  8  9  11", "19  22  25  31  38", "41  47  60  72  90"]):
        x = 60 + i * 215
        body += arrow(x + 100, 180, x + 100, 213) + text(x + 108, 201, f"thread {i}", MUTED, size=12)
        body += box(x, 216, 200, 34, values, colors[i])
    body += text(360, 280, t("The merged ranges are linked in order. The cut values come from a sample of each list.",
                             "As faixas intercaladas são ligadas em ordem. Os valores de corte vêm de uma amostra de cada lista."), MUTED, "middle", 13)
    return svg(300, t("Three threads merge three ranges of two sorted lists", "Três threads intercalam três faixas de duas listas ordenadas"), body)


def bars(t, rows, top, y, value_format):
    body = ""
    for label, value, color in rows:
        width = max(3, value / top * 340)
        body += text(280, y + 17, label, anchor="end")
        body += f'<rect x="292" y="{y}" width="{width:.1f}" height="24" rx="3" fill="{color}"/>\n'
        number = value_format.format(value)
        body += text(300 + width, y + 17, t(number, number.replace(".", ",")) + " ms", MUTED, size=13)
        y += 34
    return body


def before_after(t):
    body = text(20, 28, t("Sorting 110,011 numbers, before and after", "Ordenação de 110.011 números, antes e depois"), size=17)
    body += bars(t, [(t("2019, 1 thread", "2019, 1 thread"), 16.7, "#a3a39c"), (t("2019, 20 threads", "2019, 20 threads"), 186.7, "#d9646e"),
                     (t("now, 1 thread", "hoje, 1 thread"), 13.2, "#a3a39c"), (t("now, 20 threads", "hoje, 20 threads"), 4.7, "#2563a8")],
                 186.7, 48, "{:.1f}")
    return svg(200, t("With 20 threads the old code was 11 times slower than with one", "Com 20 threads o código antigo era 11 vezes mais lento que com uma"), body)


def strategies(t):
    data = json.loads((ROOT / "src/main/resources/demo/benchmark.json").read_text())
    names = {"LIST_PER_THREAD": t("one list per thread", "uma lista por thread"),
             "LOCK_PER_NUMBER": t("one lock per number", "um lock por número"),
             "PRODUCER_CONSUMER": t("producer and consumer", "produtor e consumidor"),
             "COMPARE_AND_SET": t("compare-and-set, no lock", "compare-and-set, sem lock")}
    rows = sorted(data["strategies"], key=lambda r: r["millis"])
    body = text(20, 28, t("10 threads, 1,000,000 numbers into one list", "10 threads, 1.000.000 de números em uma lista"), size=17)
    body += bars(t, [(names[r["strategy"]], r["millis"], "#2563a8") for r in rows], rows[-1]["millis"], 48, "{:.1f}")
    return svg(200, t("Sharing less is faster than removing the lock", "Compartilhar menos é mais rápido que tirar o lock"), body)


OUT.mkdir(parents=True, exist_ok=True)
for name, draw in (("shared-memory", shared_memory), ("race-condition", race_condition), ("fork-join", fork_join), ("speedup", speedup), ("producer-consumer", producer_consumer),
                   ("flow", flow), ("parallel-merge", parallel_merge), ("before-after", before_after), ("strategies", strategies)):
    for suffix, pick in (("", 0), (".pt-BR", 1)):
        (OUT / f"{name}{suffix}.svg").write_text(draw(lambda en, pt: (en, pt)[pick]))
