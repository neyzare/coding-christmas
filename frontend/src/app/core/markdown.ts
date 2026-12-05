import { Pipe, PipeTransform } from '@angular/core';
import { Marked } from 'marked';
import { markedHighlight } from 'marked-highlight';
import hljs from 'highlight.js/lib/core';
import plaintext from 'highlight.js/lib/languages/plaintext';

hljs.registerLanguage('plaintext', plaintext);

const marked = new Marked(
  { async: false, gfm: true },
  markedHighlight({
    langPrefix: 'hljs language-',
    highlight: (code, lang) => (hljs.getLanguage(lang) ? hljs.highlight(code, { language: lang }).value : code),
  }),
);

/** Énoncés Markdown venus de l'API. Le HTML passe ensuite par le nettoyage d'Angular via [innerHTML]. */
@Pipe({ name: 'md' })
export class MarkdownPipe implements PipeTransform {
  transform(text: string | null | undefined): string {
    return text ? (marked.parse(text) as string) : '';
  }
}
