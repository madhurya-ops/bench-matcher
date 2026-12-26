import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, errorText } from '../api';

@Component({
  selector: 'app-chat',
  imports: [FormsModule],
  templateUrl: './chat.html',
})
export class Chat {
  private api = inject(Api);

  open = signal(false);
  waiting = signal(false);
  text = signal('');
  messages = signal<{ from: 'you' | 'bot'; text: string }[]>([
    { from: 'bot', text: 'Ask me about the bench. Example: Who knows Java and is free this month?' },
  ]);

  send() {
    const question = this.text().trim();
    if (!question || this.waiting()) {
      return;
    }
    this.add('you', question);
    this.text.set('');
    this.waiting.set(true);
    this.api.chat(question).subscribe({
      next: (r) => { this.add('bot', r.reply); this.waiting.set(false); },
      error: (e) => { this.add('bot', errorText(e)); this.waiting.set(false); },
    });
  }

  private add(from: 'you' | 'bot', text: string) {
    this.messages.update((m) => [...m, { from, text }]);
  }
}