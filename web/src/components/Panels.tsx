import gsap from "gsap";
import { Printer, X } from "lucide-react";
import { EXIT } from "../motion";
import { quantity, type Lemma } from "../vocabulary";
import { Modal } from "./Modal";

const HIDDEN = { x: 48, opacity: 0 };

// Without "overwrite" a double click would toggle the entry twice and put it back.
function slideAway(item: HTMLElement | null, onGone: () => void) {
  gsap.to(item, {
    x: 32,
    opacity: 0,
    height: 0,
    paddingBlock: 0,
    marginBottom: -6,
    overflow: "hidden",
    overwrite: true,
    ...EXIT,
    onComplete: onGone,
  });
}

interface PrintProps {
  readonly chosen: readonly Lemma[];
  readonly canSelectFound: boolean;
  readonly onSelectFound: () => void;
  readonly onRemove: (id: number) => void;
  readonly onClear: () => void;
  readonly onPrint: () => void;
  readonly onClosed: () => void;
}

export function PrintPanel({
  chosen,
  canSelectFound,
  onSelectFound,
  onRemove,
  onClear,
  onPrint,
  onClosed,
}: PrintProps) {
  const count = chosen.length;
  return (
    <Modal
      className="panel"
      hidden={HIDDEN}
      title="Stampa"
      subtitle={count === 0 ? "Nessuna voce scelta" : quantity(count, "voce scelta", "voci scelte")}
      onClosed={onClosed}
    >
      {(close) => (
        <>
          {count === 0 ? (
            <p className="empty">
              Nessuna voce scelta ancora.
              <br />
              Spunta «Da stampare» su quelle che ti servono.
            </p>
          ) : (
            <ul className="print-list">
              {chosen.map((lemma) => (
                <li key={lemma.id}>
                  <div>
                    <strong>{lemma.lemma}</strong>
                    <small>N° {lemma.id}</small>
                  </div>
                  <button
                    type="button"
                    className="icon-button"
                    aria-label={`Togli ${lemma.lemma} dalla stampa`}
                    title="Togli dalla stampa"
                    onClick={(event) => slideAway(event.currentTarget.closest("li"), () => onRemove(lemma.id))}
                  >
                    <X size={16} aria-hidden="true" />
                  </button>
                </li>
              ))}
            </ul>
          )}
          <footer className="panel-footer">
            <div className="panel-row">
              <button type="button" className="button" disabled={!canSelectFound} onClick={onSelectFound}>
                Tutte le voci trovate
              </button>
              <button type="button" className="button quiet" disabled={count === 0} onClick={onClear}>
                Svuota
              </button>
            </div>
            <button
              type="button"
              className="button accent wide"
              disabled={count === 0}
              onClick={() => {
                close();
                onPrint();
              }}
            >
              <Printer size={17} aria-hidden="true" />
              {count === 0 ? "Stampa" : `Stampa ${quantity(count, "voce", "voci")}`}
            </button>
            <p className="note">Potrai scegliere la stampante dal menu di stampa del browser.</p>
          </footer>
        </>
      )}
    </Modal>
  );
}

export function PrintSheet({ chosen }: Readonly<{ chosen: readonly Lemma[] }>) {
  return (
    <section className="print-sheet" aria-hidden="true">
      <h1>Vocabolario milanese–italiano di Francesco Cherubini</h1>
      {chosen.map((lemma) => (
        <p key={lemma.id}>
          <strong>{lemma.lemma}</strong> {lemma.definition}
        </p>
      ))}
    </section>
  );
}
